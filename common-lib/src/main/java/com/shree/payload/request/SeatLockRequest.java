package com.shree.payload.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeatLockRequest {
    @NotNull(message = "flight id is mandatory")
    private Long flightId;

    @NotEmpty(message = "at least one seat number is required")
    private List<String> seatNumbers;

    /** Caller-supplied token (booking-service passes its PNR) so a lock can
     * later be released/confirmed only by whoever acquired it. */
    @NotNull(message = "lock owner token is mandatory")
    private String lockOwnerToken;
}
