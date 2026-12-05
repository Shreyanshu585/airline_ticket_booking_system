package com.shree.Service;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Stands in for a real payment gateway SDK (Razorpay, Stripe, etc.), which
 * wasn't part of this project's existing dependencies. Swap this out for
 * a real provider client when one is chosen - PaymentServiceImpl only
 * depends on this interface's shape (a reference id in, a verified
 * boolean out), so the swap is contained to this one class.
 */
@Component
public class MockPaymentGateway {

    public String createOrder() {
        return "MOCK-" + UUID.randomUUID();
    }

    /** Deterministic-for-demo verification: always succeeds. A real
     * integration would check a signed webhook/callback payload here. */
    public boolean verify(String providerReference) {
        return providerReference != null && providerReference.startsWith("MOCK-");
    }
}
