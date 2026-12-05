package com.shree.payload.response;

import com.shree.enums.SeatClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FareBreakdownResponse {
    private Long flightId;
    private SeatClass seatClass;
    private int passengerCount;
    private BigDecimal baseFarePerPassenger;
    private BigDecimal taxesPerPassenger;
    private BigDecimal totalPerPassenger;
    private BigDecimal totalAmount;
}
