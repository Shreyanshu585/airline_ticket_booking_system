package com.shree.mapper;

import com.shree.model.Fare;
import com.shree.payload.response.FareResponse;

public class FareMapper {

    public static FareResponse toResponse(Fare fare) {
        if (fare == null) {
            return null;
        }
        return FareResponse.builder()
                .id(fare.getId())
                .flightId(fare.getFlightId())
                .seatClass(fare.getSeatClass())
                .baseFare(fare.getBaseFare())
                .build();
    }
}
