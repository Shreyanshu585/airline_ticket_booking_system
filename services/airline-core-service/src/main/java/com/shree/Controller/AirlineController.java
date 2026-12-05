package com.shree.Controller;

import com.shree.Service.AirlineService;
import com.shree.enums.AirlineStatus;
import com.shree.payload.request.AirlineRequest;
import com.shree.payload.response.AirlineDropdownItem;
import com.shree.payload.response.AirlineResponse;
import com.shree.payload.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/airlines")
public class AirlineController {
    private final AirlineService airlineService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse> createAirline(@Valid @RequestBody AirlineRequest airlineRequest,
                                                         @RequestHeader("X-User-Id")Long userId){
        return ResponseEntity.status(HttpStatus.CREATED).body(airlineService.createAirline(airlineRequest,userId));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse> getAirlineByOwner(@RequestHeader("X-User-Id") Long userId) throws Exception {
        return ResponseEntity.ok(airlineService.getAirlineByOwner(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AirlineResponse> getAirlineById(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(airlineService.getAirlineById(id));
    }

    @GetMapping
    public ResponseEntity<Page<AirlineResponse>> getAllAirlines(Pageable pageable){
        return ResponseEntity.ok(airlineService.getAllAirlines(pageable));
    }

    @GetMapping("/dropdown")
    public ResponseEntity<List<AirlineDropdownItem>> getAirlinesForDropdown(){
        return ResponseEntity.ok(airlineService.getAirlineDropdown());
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ROLE_AIRLINE_OWNER','ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse>  updateAirline(@Valid @RequestBody AirlineRequest request, @RequestHeader("X-User-Id") Long userId) throws Exception {
        return ResponseEntity.ok(airlineService.updateAirlines(request,userId));
    }

    // NOTE: this method has no @DeleteMapping (or any HTTP-method annotation)
    // above it, so it was never actually reachable as an endpoint - left
    // as-is since that's a separate, non-security bug outside the scope of
    // this pass; flagged in PATCH_NOTES.
    public ResponseEntity<ApiResponse> deleteAirline(@PathVariable Long id,
                                                     @RequestHeader("X-User-Id") Long userId) throws Exception {
        airlineService.deleteAirlines(id,userId);
        ApiResponse apiResponse= new ApiResponse("airline deleted successfully");
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse> approveAirline(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(
                airlineService.changeStatusByAdmin(id, AirlineStatus.ACTIVE)
        );
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse> suspendAirline(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(
                airlineService.changeStatusByAdmin(id, AirlineStatus.INACTIVE)
        );
    }

    @PostMapping("/{id}/ban")
    @PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
    public ResponseEntity<AirlineResponse> banAirline(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(
                airlineService.changeStatusByAdmin(id, AirlineStatus.BANNED)
        );
    }
}
