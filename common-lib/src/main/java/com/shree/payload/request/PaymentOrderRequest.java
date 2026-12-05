package com.shree.payload.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentOrderRequest {
    private String pnr;
    private Long bookingId;
    private Long userId;
    private BigDecimal amount;
}
