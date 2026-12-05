package com.shree.payload.response;

import com.shree.enums.FlightStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlightResponse {
    private Long id;
    private String flightNumber;
    private Long airlineId;
    private Long aircraftId;
    private Long originAirportId;
    private Long destinationAirportId;
    private Instant departureTime;
    private Instant arrivalTime;
    private FlightStatus status;
}
