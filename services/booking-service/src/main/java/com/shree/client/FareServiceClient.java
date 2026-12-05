package com.shree.client;

import com.shree.payload.request.FareCalculationRequest;
import com.shree.payload.response.FareBreakdownResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fare-service")
public interface FareServiceClient {

    @PostMapping("/api/fares/calculate")
    FareBreakdownResponse calculate(@RequestBody FareCalculationRequest request);
}
