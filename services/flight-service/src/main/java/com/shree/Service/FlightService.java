package com.shree.Service;

import com.shree.enums.FlightStatus;
import com.shree.payload.request.FlightRequest;
import com.shree.payload.request.FlightStatusUpdateRequest;
import com.shree.payload.response.FlightResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface FlightService {
    FlightResponse createFlight(FlightRequest request) throws Exception;
    FlightResponse updateFlight(Long id, FlightRequest request) throws Exception;
    FlightResponse updateStatus(Long id, FlightStatusUpdateRequest request) throws Exception;
    void deleteFlight(Long id) throws Exception;
    FlightResponse getFlightById(Long id) throws Exception;

    Page<FlightResponse> searchFlights(Long originAirportId, Long destinationAirportId,
                                        LocalDate departureDate, Long airlineId,
                                        FlightStatus status, Pageable pageable);
}
