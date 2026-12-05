package com.shree.client;

import com.shree.payload.request.GenerateSeatMapRequest;
import com.shree.payload.response.SeatResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Used by the automatic flight setup. POST /api/seats/generate needs an airline
 * owner or admin, so this client forwards the caller's identity headers
 * (see ForwardIdentityFeignConfig).
 */
@FeignClient(name = "seat-service", configuration = ForwardIdentityFeignConfig.class)
public interface SeatServiceClient {

    @GetMapping("/api/seats/flight/{flightId}")
    List<SeatResponse> getSeatMap(@PathVariable("flightId") Long flightId);

    @PostMapping("/api/seats/generate")
    List<SeatResponse> generateSeatMap(@RequestBody GenerateSeatMapRequest request);
}
