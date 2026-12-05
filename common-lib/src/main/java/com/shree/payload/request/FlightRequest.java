package com.shree.payload.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlightRequest {

    @NotBlank(message = "flight number is mandatory")
    private String flightNumber;

    @NotNull(message = "airline id is mandatory")
    private Long airlineId;

    @NotNull(message = "aircraft id is mandatory")
    private Long aircraftId;

    @NotNull(message = "origin airport id is mandatory")
    private Long originAirportId;

    @NotNull(message = "destination airport id is mandatory")
    private Long destinationAirportId;

    @NotNull(message = "departure time is mandatory")
    @Future(message = "departure time must be in the future")
    private Instant departureTime;

    @NotNull(message = "arrival time is mandatory")
    @Future(message = "arrival time must be in the future")
    private Instant arrivalTime;
}
