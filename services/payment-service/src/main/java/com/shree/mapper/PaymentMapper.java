package com.shree.mapper;

import com.shree.model.Payment;
import com.shree.payload.response.PaymentResponse;

public class PaymentMapper {

    public static PaymentResponse toResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return PaymentResponse.builder()
                .id(payment.getId())
                .pnr(payment.getPnr())
                .bookingId(payment.getBookingId())
                .amount(payment.getAmount())
                .providerReference(payment.getProviderReference())
                .status(payment.getStatus())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
