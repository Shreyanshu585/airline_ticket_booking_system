package com.shree.external.client;

import com.shree.config.ExternalApiProperties;
import com.shree.external.dto.AviationStackResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

import static org.springframework.web.util.UriComponentsBuilder.*;

/**
 * Talks to AviationStack's free-tier /v1/flights endpoint and returns
 * the raw external records. Knows nothing about our own Flight entity -
 * that translation happens in ExternalFlightMapper.
 */
@Component
@RequiredArgsConstructor
public class ExternalFlightApiClient {

    private final RestTemplate restTemplate;
    private final ExternalApiProperties properties;

    /**
     * @param depIata optional origin airport IATA code filter, e.g. "DEL"
     * @param limit   how many flights to fetch (free tier allows up to 100)
     */
    public List<com.shree.external.dto.AviationStackFlightData> fetchFlights(String depIata, String airlineIata, int limit) {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(properties.getBaseUrl() + "/flights")
                .queryParam("access_key", properties.getKey())
                .queryParam("limit", limit);

        if (depIata != null && !depIata.isBlank()) {
            uriBuilder.queryParam("dep_iata", depIata);
        }
        if (airlineIata != null && !airlineIata.isBlank()) {
            uriBuilder.queryParam("airline_iata", airlineIata);
        }
        AviationStackResponse response = restTemplate.getForObject(uriBuilder.toUriString(), AviationStackResponse.class);

        if (response == null || response.getData() == null) {
            return Collections.emptyList();
        }
        return response.getData();
    }
}
