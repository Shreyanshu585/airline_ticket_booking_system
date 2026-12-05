package com.shree.payload.response;

import com.shree.enums.BookingStatus;
import com.shree.enums.SeatClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingResponse {
    private Long id;
    private String pnr;
    private Long userId;
    private Long flightId;
    private SeatClass seatClass;
    private BookingStatus status;
    private BigDecimal totalAmount;
    private List<PassengerResponse> passengers;
    private Instant createdAt;

    /** Populated only right after creation, when a payment was just initiated. */
    private String paymentReference;
}
