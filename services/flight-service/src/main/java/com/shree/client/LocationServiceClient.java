package com.shree.client;

import com.shree.payload.response.AirportResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "location-service")
public interface LocationServiceClient {

    @GetMapping("/api/airports/{id}")
    AirportResponse getAirportById(@PathVariable("id") Long id);

    // Added for the external-flight-data sync job, to resolve an
    // AviationStack IATA airport code (e.g. "DEL") to our internal
    // airportId. This calls the existing GET /api/airports endpoint
    // in location-service - no change needed over there.
    @GetMapping("/api/airports")
    List<AirportResponse> getAllAirports();
}
