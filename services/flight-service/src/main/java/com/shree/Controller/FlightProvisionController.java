package com.shree.Controller;

import com.shree.provisioning.FlightProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Manual triggers for the automatic seat-map + fare setup. New flights are set up
 * automatically, so these are for flights created before the feature existed, or for
 * a retry after seat-service / fare-service were down.
 *
 *   POST /api/flights/{id}/provision                 -> set up one flight
 *   POST /api/flights/provision-missing[?airlineId=] -> set up every upcoming flight that needs it
 *
 * Both are safe to repeat: existing seat maps and fares are never replaced.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/flights")
public class FlightProvisionController {

    private final FlightProvisioningService provisioningService;

    @PostMapping("/{id}/provision")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<FlightProvisioningService.Result> provisionOne(@PathVariable Long id) {
        return ResponseEntity.ok(provisioningService.provision(id));
    }

    @PostMapping("/provision-missing")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<FlightProvisioningService.BatchResult> provisionMissing(
            @RequestParam(required = false) Long airlineId) {
        return ResponseEntity.ok(provisioningService.provisionMissing(airlineId));
    }
}
