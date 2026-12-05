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
public class FareResponse {
    private Long id;
    private Long flightId;
    private SeatClass seatClass;
    private BigDecimal baseFare;
}
