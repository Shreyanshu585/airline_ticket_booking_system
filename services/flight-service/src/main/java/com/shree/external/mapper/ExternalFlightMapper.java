package com.shree.external.mapper;

import com.shree.external.dto.AviationStackFlightData;
import com.shree.payload.request.FlightRequest;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Converts one AviationStack record into our OWN FlightRequest DTO -
 * the exact same object FlightController/FlightService already accept
 * from a normal admin-created flight. Nothing downstream of this needs
 * to know the data came from an external API.
 */
public class ExternalFlightMapper {

    public static FlightRequest toFlightRequest(AviationStackFlightData source,
                                                   Long airlineId,
                                                   Long aircraftId,
                                                   Long originAirportId,
                                                   Long destinationAirportId) {
        return FlightRequest.builder()
                .flightNumber(buildFlightNumber(source))
                .airlineId(airlineId)
                .aircraftId(aircraftId)
                .originAirportId(originAirportId)
                .destinationAirportId(destinationAirportId)
                .departureTime(parseInstant(source.getDeparture().getScheduled()))
                .arrivalTime(parseInstant(source.getArrival().getScheduled()))
                .build();
    }

    private static String buildFlightNumber(AviationStackFlightData source) {
        // Prefer the airline's own IATA flight code (e.g. "6E202"); fall
        // back to the airline name + raw number if it's missing.
        if (source.getFlight() != null && source.getFlight().getIata() != null) {
            return source.getFlight().getIata();
        }
        String airlineIata = source.getAirline() != null ? source.getAirline().getIata() : "XX";
        String number = source.getFlight() != null ? source.getFlight().getNumber() : "000";
        return airlineIata + number;
    }

    private static Instant parseInstant(String aviationStackTimestamp) {
        if (aviationStackTimestamp == null) {
            return null;
        }
        // AviationStack sends e.g. "2026-10-02T14:30:00+00:00"
        return OffsetDateTime.parse(aviationStackTimestamp, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant();
    }
}
