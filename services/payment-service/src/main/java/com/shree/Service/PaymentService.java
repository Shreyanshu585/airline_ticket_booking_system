package com.shree.Service;

import com.shree.payload.request.PaymentOrderRequest;
import com.shree.payload.response.PaymentOrderResponse;
import com.shree.payload.response.PaymentResponse;

public interface PaymentService {
    PaymentOrderResponse createOrder(PaymentOrderRequest request);

    /** Verifies (via the mock gateway) and reports the outcome back to
     * booking-service synchronously - seat reservation is time-sensitive. */
    PaymentResponse verifyPayment(String providerReference) throws Exception;

    PaymentResponse getByPnr(String pnr) throws Exception;
}
