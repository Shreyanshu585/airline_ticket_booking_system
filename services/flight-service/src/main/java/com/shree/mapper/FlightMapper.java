package com.shree.mapper;

import com.shree.model.Flight;
import com.shree.payload.request.FlightRequest;
import com.shree.payload.response.FlightResponse;

public class FlightMapper {

    public static Flight toEntity(FlightRequest request) {
        if (request == null) {
            return null;
        }
        return Flight.builder()
                .flightNumber(request.getFlightNumber())
                .airlineId(request.getAirlineId())
                .aircraftId(request.getAircraftId())
                .originAirportId(request.getOriginAirportId())
                .destinationAirportId(request.getDestinationAirportId())
                .departureTime(request.getDepartureTime())
                .arrivalTime(request.getArrivalTime())
                .build();
    }

    public static FlightResponse toResponse(Flight flight) {
        if (flight == null) {
            return null;
        }
        return FlightResponse.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .airlineId(flight.getAirlineId())
                .aircraftId(flight.getAircraftId())
                .originAirportId(flight.getOriginAirportId())
                .destinationAirportId(flight.getDestinationAirportId())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .status(flight.getStatus())
                .build();
    }

    public static void updateEntity(FlightRequest request, Flight existing) {
        if (request == null || existing == null) {
            return;
        }
        if (request.getFlightNumber() != null) existing.setFlightNumber(request.getFlightNumber());
        if (request.getAirlineId() != null) existing.setAirlineId(request.getAirlineId());
        if (request.getAircraftId() != null) existing.setAircraftId(request.getAircraftId());
        if (request.getOriginAirportId() != null) existing.setOriginAirportId(request.getOriginAirportId());
        if (request.getDestinationAirportId() != null) existing.setDestinationAirportId(request.getDestinationAirportId());
        if (request.getDepartureTime() != null) existing.setDepartureTime(request.getDepartureTime());
        if (request.getArrivalTime() != null) existing.setArrivalTime(request.getArrivalTime());
    }
}
