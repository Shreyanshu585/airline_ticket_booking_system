package com.shree.payload.request;

import com.shree.enums.SeatClass;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingRequest {
    @NotNull(message = "flight id is mandatory")
    private Long flightId;

    @NotNull(message = "seat class is mandatory")
    private SeatClass seatClass;

    @NotEmpty(message = "at least one passenger is required")
    @Valid
    private List<PassengerRequest> passengers;
}
