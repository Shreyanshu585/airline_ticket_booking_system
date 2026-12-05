package com.shree.external.service;

import com.shree.Repository.FlightRepository;
import com.shree.Service.FlightService;
import com.shree.client.AirlineCoreServiceClient;
import com.shree.client.LocationServiceClient;
import com.shree.external.client.ExternalFlightApiClient;
import com.shree.external.dto.AviationStackFlightData;
import com.shree.external.mapper.ExternalFlightMapper;
import com.shree.model.Flight;
import com.shree.payload.request.FlightRequest;
import com.shree.payload.response.AirlineDropdownItem;
import com.shree.payload.response.AirportResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Orchestrates the external -> internal sync:
 *   1. fetch raw records from AviationStack
 *   2. build iataCode -> internal id lookup maps (airports, airlines)
 *   3. for each record, resolve ids, map to FlightRequest, and reuse the
 *      EXISTING flightService.createFlight()/updateFlight() - this is
 *      the key point, no booking/seat/fare/payment logic changes at all.
 *
 * aircraftId is NOT resolved from the external data (free flight APIs
 * don't reliably map to a specific fleet aircraft you own), so the
 * caller must supply a defaultAircraftId that already exists in
 * airline-core-service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FlightSyncService {

    private final ExternalFlightApiClient externalFlightApiClient;
    private final AirlineCoreServiceClient airlineCoreServiceClient;
    private final LocationServiceClient locationServiceClient;
    private final FlightService flightService;
    private final FlightRepository flightRepository;

    public SyncResult syncFromExternalApi(String depIata, String airlineIata, int limit, Long defaultAircraftId) {
        List<AviationStackFlightData> externalFlights = externalFlightApiClient.fetchFlights(depIata, airlineIata, limit);

        Map<String, Long> airlineIataToId = loadAirlineLookup();
        Map<String, Long> airportIataToId = loadAirportLookup();

        int created = 0;
        int updated = 0;
        int skipped = 0;

        for (AviationStackFlightData external : externalFlights) {
            try {
                // Named flightAirlineIata (not airlineIata) because airlineIata is
                // already this method's request-filter parameter - reusing the name
                // would not compile, and reading the parameter here would always be
                // null on calls that don't pass ?airlineIata=.
                String flightAirlineIata = external.getAirline() != null ? external.getAirline().getIata() : null;
                String originIata = external.getDeparture() != null ? external.getDeparture().getIata() : null;
                String destIata = external.getArrival() != null ? external.getArrival().getIata() : null;

                Long airlineId = airlineIataToId.get(flightAirlineIata);
                Long originAirportId = airportIataToId.get(originIata);
                Long destinationAirportId = airportIataToId.get(destIata);

                if (airlineId == null || originAirportId == null || destinationAirportId == null) {
                    // Says exactly which of the three is missing from YOUR database,
                    // so you know what to add (an airline, or which airport).
                    log.warn("Skipping external flight {} - not in your database: {}{}{}",
                            describeFlight(external),
                            airlineId == null ? "airline " + flightAirlineIata + "; " : "",
                            originAirportId == null ? "origin airport " + originIata + "; " : "",
                            destinationAirportId == null ? "destination airport " + destIata + "; " : "");
                    skipped++;
                    continue;
                }

                FlightRequest request = ExternalFlightMapper.toFlightRequest(
                        external, airlineId, defaultAircraftId, originAirportId, destinationAirportId);

                if (request.getDepartureTime() == null || request.getArrivalTime() == null) {
                    log.warn("Skipping external flight {} - missing scheduled departure/arrival time", describeFlight(external));
                    skipped++;
                    continue;
                }

                var existing = flightRepository.findByFlightNumber(request.getFlightNumber());
                if (existing.isPresent()) {
                    flightService.updateFlight(existing.get().getId(), request);
                    updated++;
                } else {
                    flightService.createFlight(request);
                    created++;
                }
            } catch (Exception e) {
                // One bad record (e.g. a reference that fails validateReferences)
                // should never fail the whole batch.
                log.warn("Skipping external flight {} - {}", describeFlight(external), e.getMessage());
                skipped++;
            }
        }

        return new SyncResult(externalFlights.size(), created, updated, skipped);
    }

    private Map<String, Long> loadAirlineLookup() {
        List<AirlineDropdownItem> airlines = airlineCoreServiceClient.getAirlineDropdown();
        return airlines.stream()
                .filter(a -> a.getIataCode() != null)
                .collect(Collectors.toMap(AirlineDropdownItem::getIataCode, AirlineDropdownItem::getId, (a, b) -> a));
    }

    private Map<String, Long> loadAirportLookup() {
        List<AirportResponse> airports = locationServiceClient.getAllAirports();
        return airports.stream()
                .filter(a -> a.getIataCode() != null)
                .collect(Collectors.toMap(AirportResponse::getIataCode, AirportResponse::getId, (a, b) -> a));
    }

    private String describeFlight(AviationStackFlightData f) {
        if (f.getFlight() != null && f.getFlight().getIata() != null) {
            return f.getFlight().getIata();
        }
        return "unknown";
    }

    public record SyncResult(int fetched, int created, int updated, int skipped) {}
}