package com.shree.Controller;

import com.shree.Service.AircraftService;
import com.shree.payload.request.AircraftRequest;
import com.shree.payload.response.AircraftResponse;
import com.shree.payload.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * This controller was missing even though AircraftService/AircraftServiceImpl
 * were fully implemented - added to expose that existing logic over REST,
 * matching AirlineController's conventions exactly. Also needed so
 * flight-service's AirlineCoreServiceClient (a new Feign client) has an
 * actual endpoint to validate an aircraftId against.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/aircraft")
public class AircraftController {

    private final AircraftService aircraftService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AircraftResponse> createAircraft(@Valid @RequestBody AircraftRequest request,
                                                           @RequestHeader("X-User-Id") Long ownerId) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(aircraftService.createAircraft(request, ownerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftResponse> getAircraftById(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(aircraftService.getById(id));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<List<AircraftResponse>> getAircraftByOwner(@RequestHeader("X-User-Id") Long ownerId) throws Exception {
        return ResponseEntity.ok(aircraftService.listAircraftByOwner(ownerId));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AircraftResponse> updateAircraft(@Valid @RequestBody AircraftRequest request,
                                                           @RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(aircraftService.updateAircraft(request, ownerId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse> deleteAircraft(@PathVariable Long id,
                                                      @RequestHeader("X-User-Id") Long ownerId) {
        aircraftService.deleteAircraft(id, ownerId);
        return ResponseEntity.ok(new ApiResponse("Aircraft deleted successfully"));
    }
}
