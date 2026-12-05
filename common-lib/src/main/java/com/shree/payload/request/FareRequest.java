package com.shree.payload.request;

import com.shree.enums.SeatClass;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FareRequest {
    @NotNull(message = "flight id is mandatory")
    private Long flightId;

    @NotNull(message = "seat class is mandatory")
    private SeatClass seatClass;

    @NotNull(message = "base fare is mandatory")
    @DecimalMin(value = "0.0", inclusive = false, message = "base fare must be positive")
    private BigDecimal baseFare;
}
