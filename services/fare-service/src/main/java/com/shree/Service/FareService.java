package com.shree.Service;

import com.shree.payload.request.FareCalculationRequest;
import com.shree.payload.request.FareRequest;
import com.shree.payload.response.FareBreakdownResponse;
import com.shree.payload.response.FareResponse;

public interface FareService {
    FareResponse createOrUpdateFare(FareRequest request);
    FareResponse getFare(Long flightId, com.shree.enums.SeatClass seatClass) throws Exception;
    FareBreakdownResponse calculate(FareCalculationRequest request) throws Exception;
}
