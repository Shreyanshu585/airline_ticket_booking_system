package com.shree.Controller;

import com.shree.Service.SeatService;
import com.shree.payload.request.GenerateSeatMapRequest;
import com.shree.payload.request.SeatLockRequest;
import com.shree.payload.request.SeatReleaseRequest;
import com.shree.payload.request.SeatReserveRequest;
import com.shree.payload.response.ApiResponse;
import com.shree.payload.response.SeatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<List<SeatResponse>> generateSeatMap(@Valid @RequestBody GenerateSeatMapRequest request) throws Exception {
        List<SeatResponse> seats = seatService.generateSeatMap(
                request.getFlightId(), request.getEconomySeats(), request.getPremiumEconomySeats(),
                request.getBusinessSeats(), request.getFirstClassSeats());
        return ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }

    @GetMapping("/flight/{flightId}")
    public ResponseEntity<List<SeatResponse>> getSeatMap(@PathVariable Long flightId) {
        return ResponseEntity.ok(seatService.getSeatMap(flightId));
    }

    // lock/unlock/reserve/release are deliberately left open (no @PreAuthorize
    // beyond "must be a recognized request") - they're exercised by any
    // traveler's normal booking flow, not just airline partners.

    @PostMapping("/lock")
    public ResponseEntity<ApiResponse> lockSeats(@Valid @RequestBody SeatLockRequest request) throws Exception {
        seatService.lockSeats(request);
        return ResponseEntity.ok(new ApiResponse("Seats locked successfully"));
    }

    @PostMapping("/unlock")
    public ResponseEntity<ApiResponse> unlockSeats(@Valid @RequestBody SeatLockRequest request) {
        seatService.unlockSeats(request);
        return ResponseEntity.ok(new ApiResponse("Seats unlocked successfully"));
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse> confirmReservation(@Valid @RequestBody SeatReserveRequest request) throws Exception {
        seatService.confirmReservation(request.getFlightId(), request.getSeatNumbers(), request.getLockOwnerToken());
        return ResponseEntity.ok(new ApiResponse("Seats reserved successfully"));
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse> releaseReservation(@Valid @RequestBody SeatReleaseRequest request) {
        seatService.releaseReservation(request.getFlightId(), request.getSeatNumbers());
        return ResponseEntity.ok(new ApiResponse("Seats released successfully"));
    }
}
