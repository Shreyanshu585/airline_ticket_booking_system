package com.shree.Service.Impl;

import com.shree.Repository.PaymentRepository;
import com.shree.Service.MockPaymentGateway;
import com.shree.Service.PaymentService;
import com.shree.client.BookingServiceClient;
import com.shree.enums.PaymentStatus;
import com.shree.mapper.PaymentMapper;
import com.shree.model.Payment;
import com.shree.payload.request.PaymentCallbackRequest;
import com.shree.payload.request.PaymentOrderRequest;
import com.shree.payload.response.PaymentOrderResponse;
import com.shree.payload.response.PaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final MockPaymentGateway paymentGateway;
    private final BookingServiceClient bookingServiceClient;

    @Override
    @Transactional
    public PaymentOrderResponse createOrder(PaymentOrderRequest request) {
        String providerReference = paymentGateway.createOrder();

        Payment payment = Payment.builder()
                .bookingId(request.getBookingId())
                .pnr(request.getPnr())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .providerReference(providerReference)
                .status(PaymentStatus.CREATED)
                .build();
        paymentRepository.save(payment);

        return PaymentOrderResponse.builder().providerReference(providerReference).build();
    }

    @Override
    @Transactional
    public PaymentResponse verifyPayment(String providerReference) throws Exception {
        Payment payment = paymentRepository.findByProviderReference(providerReference)
                .orElseThrow(() -> new Exception("Payment not found for reference: " + providerReference));

        boolean verified = paymentGateway.verify(providerReference);

        if (!verified) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Gateway verification failed");
            payment = paymentRepository.save(payment);

            try {
                bookingServiceClient.notifyPaymentFailed(payment.getPnr(),
                        PaymentCallbackRequest.builder().reference("Gateway verification failed").build());
            } catch (Exception e) {
                log.error("Failed to notify booking-service of payment failure for PNR {}", payment.getPnr(), e);
            }
            throw new Exception("Payment verification failed");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        payment = paymentRepository.save(payment);

        // Synchronous callback - reserving the seat permanently is
        // business-critical and time-sensitive, so this cannot be left to
        // an asynchronous mechanism the way a notification could be.
        bookingServiceClient.notifyPaymentSuccess(payment.getPnr(),
                PaymentCallbackRequest.builder().reference(payment.getProviderReference()).build());

        return PaymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse getByPnr(String pnr) throws Exception {
        return paymentRepository.findByPnr(pnr)
                .map(PaymentMapper::toResponse)
                .orElseThrow(() -> new Exception("Payment not found for PNR: " + pnr));
    }
}
