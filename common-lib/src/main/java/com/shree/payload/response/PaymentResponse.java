package com.shree.payload.response;

import com.shree.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    private Long id;
    private String pnr;
    private Long bookingId;
    private BigDecimal amount;
    private String providerReference;
    private PaymentStatus status;
    private String failureReason;
    private Instant createdAt;
}
