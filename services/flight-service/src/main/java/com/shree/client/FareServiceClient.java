package com.shree.client;

import com.shree.enums.SeatClass;
import com.shree.payload.request.FareRequest;
import com.shree.payload.response.FareResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Used by the automatic flight setup. POST /api/fares needs an airline owner or
 * admin, so this client forwards the caller's identity headers.
 *
 * getFare answers 404 when no fare exists yet - the setup code treats that as
 * "create one" and leaves any fare an admin already set untouched.
 */
@FeignClient(name = "fare-service", configuration = ForwardIdentityFeignConfig.class)
public interface FareServiceClient {

    @GetMapping("/api/fares/flight/{flightId}")
    FareResponse getFare(@PathVariable("flightId") Long flightId, @RequestParam("seatClass") SeatClass seatClass);

    @PostMapping("/api/fares")
    FareResponse saveFare(@RequestBody FareRequest request);
}
