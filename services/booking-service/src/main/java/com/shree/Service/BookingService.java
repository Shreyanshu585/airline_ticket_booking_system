package com.shree.Service;

import com.shree.payload.request.BookingRequest;
import com.shree.payload.response.BookingResponse;

import java.util.List;

public interface BookingService {

    /** Full create flow: validate flight, lock seats, price the fare,
     * persist a PAYMENT_PENDING booking, and open a payment order. */
    BookingResponse createBooking(Long userId, BookingRequest request) throws Exception;

    BookingResponse getByPnr(String pnr) throws Exception;
    List<BookingResponse> getBookingsForUser(Long userId);

    /** Called after payment-service verifies a successful payment. */
    BookingResponse confirmPayment(String pnr, String paymentReference) throws Exception;

    /** Called after payment-service reports a failed/declined payment. */
    BookingResponse failPayment(String pnr, String reason) throws Exception;

    BookingResponse cancelBooking(String pnr) throws Exception;
}
