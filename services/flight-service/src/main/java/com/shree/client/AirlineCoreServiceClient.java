package com.shree.client;

import com.shree.payload.response.AircraftResponse;
import com.shree.payload.response.AirlineDropdownItem;
import com.shree.payload.response.AirlineResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "airline-core-service")
public interface AirlineCoreServiceClient {

    @GetMapping("/api/airlines/{id}")
    AirlineResponse getAirlineById(@PathVariable("id") Long id);

    @GetMapping("/api/aircraft/{id}")
    AircraftResponse getAircraftById(@PathVariable("id") Long id);

    // Added for the external-flight-data sync job, to resolve an
    // AviationStack IATA airline code (e.g. "6E") to our internal
    // airlineId. Calls the existing GET /api/airlines/dropdown endpoint
    // in airline-core-service, which already returns iataCode - no
    // change needed over there.
    @GetMapping("/api/airlines/dropdown")
    List<AirlineDropdownItem> getAirlineDropdown();
}
