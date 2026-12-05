package com.shree.mapper;

import com.shree.model.Seat;
import com.shree.payload.response.SeatResponse;

public class SeatMapper {

    public static SeatResponse toResponse(Seat seat) {
        if (seat == null) {
            return null;
        }
        return SeatResponse.builder()
                .id(seat.getId())
                .flightId(seat.getFlightId())
                .seatNumber(seat.getSeatNumber())
                .seatClass(seat.getSeatClass())
                .status(seat.getStatus())
                .build();
    }
}
