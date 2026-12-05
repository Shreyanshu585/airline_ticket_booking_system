package com.shree.Service.Impl;

import com.shree.Repository.FlightRepository;
import com.shree.Repository.FlightSpecification;
import com.shree.Service.FlightService;
import com.shree.client.AirlineCoreServiceClient;
import com.shree.client.LocationServiceClient;
import com.shree.enums.FlightStatus;
import com.shree.mapper.FlightMapper;
import com.shree.model.Flight;
import com.shree.payload.request.FlightRequest;
import com.shree.payload.request.FlightStatusUpdateRequest;
import com.shree.payload.response.FlightResponse;
import com.shree.config.AutoSetupProperties;
import com.shree.provisioning.FlightProvisioningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final AirlineCoreServiceClient airlineCoreServiceClient;
    private final LocationServiceClient locationServiceClient;
    private final FlightProvisioningService provisioningService;
    private final AutoSetupProperties autoSetupProperties;

    @Override
    public FlightResponse createFlight(FlightRequest request) throws Exception {
        if (flightRepository.existsByFlightNumber(request.getFlightNumber())) {
            throw new Exception("Flight number already exists: " + request.getFlightNumber());
        }
        validateReferences(request);

        Flight flight = FlightMapper.toEntity(request);
        Flight saved = flightRepository.save(flight);
        autoSetup(saved.getId());
        return FlightMapper.toResponse(saved);
    }

    @Override
    public FlightResponse updateFlight(Long id, FlightRequest request) throws Exception {
        Flight flight = findOrThrow(id);
        validateReferences(request);
        FlightMapper.updateEntity(request, flight);
        Flight saved = flightRepository.save(flight);
        // Also on update, so re-syncing or editing an older flight finishes any setup it missed.
        autoSetup(saved.getId());
        return FlightMapper.toResponse(saved);
    }

    /**
     * Gives the flight its seat map and fares so travelers can book it straight away.
     * Never throws: the flight is already saved, and anything that failed here can be
     * finished later via POST /api/flights/{id}/provision.
     */
    private void autoSetup(Long flightId) {
        if (!autoSetupProperties.isEnabled()) {
            return;
        }
        try {
            provisioningService.provision(flightId);
        } catch (Exception e) {
            log.warn("Auto-setup for flight {} failed: {}", flightId, e.getMessage());
        }
    }

    @Override
    public FlightResponse updateStatus(Long id, FlightStatusUpdateRequest request) throws Exception {
        Flight flight = findOrThrow(id);
        flight.setStatus(request.getStatus());
        return FlightMapper.toResponse(flightRepository.save(flight));
    }

    @Override
    public void deleteFlight(Long id) throws Exception {
        Flight flight = findOrThrow(id);
        flightRepository.delete(flight);
    }

    @Override
    public FlightResponse getFlightById(Long id) throws Exception {
        return FlightMapper.toResponse(findOrThrow(id));
    }

    @Override
    public Page<FlightResponse> searchFlights(Long originAirportId, Long destinationAirportId,
                                              LocalDate departureDate, Long airlineId,
                                              FlightStatus status, Pageable pageable) {
        return flightRepository
                .findAll(FlightSpecification.search(originAirportId, destinationAirportId, departureDate, airlineId, status), pageable)
                .map(FlightMapper::toResponse);
    }

    private Flight findOrThrow(Long id) throws Exception {
        return flightRepository.findById(id)
                .orElseThrow(() -> new Exception("Flight not found with id: " + id));
    }

    /**
     * Calls out to airline-core-service and location-service to confirm the
     * referenced ids actually exist before this service commits to them -
     * these are plain foreign-key Longs (not JPA relations) because each id
     * lives in a different service's database.
     */
    private void validateReferences(FlightRequest request) throws Exception {
        try {
            if (airlineCoreServiceClient.getAirlineById(request.getAirlineId()) == null) {
                throw new Exception("Airline not found with id: " + request.getAirlineId());
            }
            if (airlineCoreServiceClient.getAircraftById(request.getAircraftId()) == null) {
                throw new Exception("Aircraft not found with id: " + request.getAircraftId());
            }
            if (locationServiceClient.getAirportById(request.getOriginAirportId()) == null) {
                throw new Exception("Origin airport not found with id: " + request.getOriginAirportId());
            }
            if (locationServiceClient.getAirportById(request.getDestinationAirportId()) == null) {
                throw new Exception("Destination airport not found with id: " + request.getDestinationAirportId());
            }
        } catch (feign.FeignException.NotFound e) {
            throw new Exception("One or more referenced ids do not exist: " + e.getMessage());
        }
    }
}
