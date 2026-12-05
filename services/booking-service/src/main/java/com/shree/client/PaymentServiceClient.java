package com.shree.client;

import com.shree.payload.request.PaymentOrderRequest;
import com.shree.payload.response.PaymentOrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service")
public interface PaymentServiceClient {

    @PostMapping("/api/payments/orders")
    PaymentOrderResponse createOrder(@RequestBody PaymentOrderRequest request);
}
