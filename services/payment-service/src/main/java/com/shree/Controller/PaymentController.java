package com.shree.Controller;

import com.shree.Service.PaymentService;
import com.shree.payload.request.PaymentOrderRequest;
import com.shree.payload.request.VerifyPaymentRequest;
import com.shree.payload.response.PaymentOrderResponse;
import com.shree.payload.response.PaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders")
    public ResponseEntity<PaymentOrderResponse> createOrder(@Valid @RequestBody PaymentOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createOrder(request));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verify(@Valid @RequestBody VerifyPaymentRequest request) throws Exception {
        return ResponseEntity.ok(paymentService.verifyPayment(request.getProviderReference()));
    }

    @GetMapping("/pnr/{pnr}")
    public ResponseEntity<PaymentResponse> getByPnr(@PathVariable String pnr) throws Exception {
        return ResponseEntity.ok(paymentService.getByPnr(pnr));
    }
}
