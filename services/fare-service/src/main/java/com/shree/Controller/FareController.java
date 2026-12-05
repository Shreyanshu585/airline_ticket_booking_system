package com.shree.Controller;

import com.shree.Service.FareService;
import com.shree.enums.SeatClass;
import com.shree.payload.request.FareCalculationRequest;
import com.shree.payload.request.FareRequest;
import com.shree.payload.response.FareBreakdownResponse;
import com.shree.payload.response.FareResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fares")
public class FareController {

    private final FareService fareService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<FareResponse> createOrUpdateFare(@Valid @RequestBody FareRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fareService.createOrUpdateFare(request));
    }

    @GetMapping("/flight/{flightId}")
    public ResponseEntity<FareResponse> getFare(@PathVariable Long flightId, @RequestParam SeatClass seatClass) throws Exception {
        return ResponseEntity.ok(fareService.getFare(flightId, seatClass));
    }

    @PostMapping("/calculate")
    public ResponseEntity<FareBreakdownResponse> calculate(@Valid @RequestBody FareCalculationRequest request) throws Exception {
        return ResponseEntity.ok(fareService.calculate(request));
    }
}
