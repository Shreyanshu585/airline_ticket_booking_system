package com.shree.payload.response;

import com.shree.enums.SeatClass;
import com.shree.enums.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeatResponse {
    private Long id;
    private Long flightId;
    private String seatNumber;
    private SeatClass seatClass;
    private SeatStatus status;
}
