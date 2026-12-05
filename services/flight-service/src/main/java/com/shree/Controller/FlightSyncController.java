package com.shree.Controller;

import com.shree.external.service.FlightSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Admin-only trigger for the external-flight-data sync. Kept separate
 * from FlightController since this is an operational/admin action, not
 * part of the normal flight CRUD API that AIRLINE_OWNER/SYSTEM_ADMIN
 * already use.
 *
 * Filter by airlineIata (recommended) when you want every result to
 * belong to an airline you've already seeded, e.g. airlineIata=6E for
 * IndiGo. depIata narrows by departure airport instead - useful, but it
 * says nothing about which airline operates the flight, so a busy
 * international hub like BOM returns many airlines you likely haven't
 * created. The two can be combined.
 *
 * Example call (see Postman section below):
 *   POST /api/flights/sync/external?airlineIata=6E&limit=10&defaultAircraftId=1
 *   Authorization: Bearer <SYSTEM_ADMIN token>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/flights/sync")
public class FlightSyncController {

    private final FlightSyncService flightSyncService;

    @PostMapping("/external")
    @PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<FlightSyncService.SyncResult> syncFromExternalApi(
            @RequestParam(required = false) String depIata,
            @RequestParam(required = false) String airlineIata,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam Long defaultAircraftId) {
        return ResponseEntity.ok(flightSyncService.syncFromExternalApi(depIata, airlineIata, limit, defaultAircraftId));
    }
}