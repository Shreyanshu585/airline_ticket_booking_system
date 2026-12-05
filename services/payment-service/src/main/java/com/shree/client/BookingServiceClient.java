package com.shree.client;

import com.shree.payload.request.PaymentCallbackRequest;
import com.shree.payload.response.BookingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "booking-service")
public interface BookingServiceClient {

    @PostMapping("/api/bookings/internal/pnr/{pnr}/payment-success")
    BookingResponse notifyPaymentSuccess(@PathVariable("pnr") String pnr, @RequestBody PaymentCallbackRequest request);

    @PostMapping("/api/bookings/internal/pnr/{pnr}/payment-failed")
    BookingResponse notifyPaymentFailed(@PathVariable("pnr") String pnr, @RequestBody PaymentCallbackRequest request);
}
