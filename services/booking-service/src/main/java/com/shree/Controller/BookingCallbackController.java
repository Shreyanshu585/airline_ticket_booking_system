package com.shree.Controller;

import com.shree.Service.BookingService;
import com.shree.payload.request.PaymentCallbackRequest;
import com.shree.payload.response.BookingResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Not customer-facing - called by payment-service's own Feign client once
 * it has verified a Razorpay-style payment (success or failure) for a
 * booking. This is the one synchronous cross-service callback in the
 * flow: reserving a seat permanently is time-sensitive and business
 * critical, so it cannot wait on any asynchronous mechanism.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings/internal")
public class BookingCallbackController {

    private final BookingService bookingService;

    @PostMapping("/pnr/{pnr}/payment-success")
    public ResponseEntity<BookingResponse> paymentSucceeded(@PathVariable String pnr,
                                                              @Valid @RequestBody PaymentCallbackRequest request) throws Exception {
        return ResponseEntity.ok(bookingService.confirmPayment(pnr, request.getReference()));
    }

    @PostMapping("/pnr/{pnr}/payment-failed")
    public ResponseEntity<BookingResponse> paymentFailed(@PathVariable String pnr,
                                                           @Valid @RequestBody PaymentCallbackRequest request) throws Exception {
        return ResponseEntity.ok(bookingService.failPayment(pnr, request.getReference()));
    }
}
