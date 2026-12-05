package com.shree.payload.request;

import com.shree.enums.SeatClass;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FareCalculationRequest {
    @NotNull(message = "flight id is mandatory")
    private Long flightId;

    @NotNull(message = "seat class is mandatory")
    private SeatClass seatClass;

    @Min(value = 1, message = "passenger count must be at least 1")
    private int passengerCount;
}
