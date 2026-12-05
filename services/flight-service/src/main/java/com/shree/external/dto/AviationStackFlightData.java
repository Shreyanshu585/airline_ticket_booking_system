package com.shree.external.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maps one element of AviationStack's "data" array from
 * GET http://api.aviationstack.com/v1/flights
 *
 * Only the fields this project actually needs are mapped - the real
 * response has more (live position, terminal/gate, codeshare, etc).
 * @JsonIgnoreProperties(ignoreUnknown = true) means any extra fields
 * AviationStack sends are simply ignored instead of breaking parsing.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AviationStackFlightData {

    @JsonProperty("flight_date")
    private String flightDate;

    @JsonProperty("flight_status")
    private String flightStatus;

    private AirportLeg departure;
    private AirportLeg arrival;
    private AirlineInfo airline;
    private FlightInfo flight;

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AirportLeg {
        private String airport;
        private String iata;
        private String scheduled;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AirlineInfo {
        private String name;
        private String iata;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FlightInfo {
        private String number;
        private String iata;
    }
}
