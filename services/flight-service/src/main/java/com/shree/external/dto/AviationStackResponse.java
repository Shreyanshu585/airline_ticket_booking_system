package com.shree.external.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Top-level shape of AviationStack's response:
 * { "pagination": {...}, "data": [ {...}, {...} ] }
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AviationStackResponse {
    private List<AviationStackFlightData> data;
}
