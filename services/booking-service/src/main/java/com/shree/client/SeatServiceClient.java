package com.shree.client;

import com.shree.payload.request.SeatLockRequest;
import com.shree.payload.request.SeatReleaseRequest;
import com.shree.payload.request.SeatReserveRequest;
import com.shree.payload.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "seat-service")
public interface SeatServiceClient {

    @PostMapping("/api/seats/lock")
    ApiResponse lockSeats(@RequestBody SeatLockRequest request);

    @PostMapping("/api/seats/unlock")
    ApiResponse unlockSeats(@RequestBody SeatLockRequest request);

    @PostMapping("/api/seats/reserve")
    ApiResponse reserveSeats(@RequestBody SeatReserveRequest request);

    @PostMapping("/api/seats/release")
    ApiResponse releaseSeats(@RequestBody SeatReleaseRequest request);
}
