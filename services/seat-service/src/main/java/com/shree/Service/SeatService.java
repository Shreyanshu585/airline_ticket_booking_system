package com.shree.Service;

import com.shree.payload.request.SeatLockRequest;
import com.shree.payload.response.SeatResponse;

import java.util.List;

public interface SeatService {
    List<SeatResponse> generateSeatMap(Long flightId, int economySeats, int premiumEconomySeats,
                                        int businessSeats, int firstClassSeats) throws Exception;
    List<SeatResponse> getSeatMap(Long flightId);

    void lockSeats(SeatLockRequest request) throws Exception;
    void unlockSeats(SeatLockRequest request);

    void confirmReservation(Long flightId, List<String> seatNumbers, String lockOwnerToken) throws Exception;
    void releaseReservation(Long flightId, List<String> seatNumbers);
}
