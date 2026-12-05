package com.shree.Service.Impl;

import com.shree.Repository.FareRepository;
import com.shree.Service.FareService;
import com.shree.config.FareProperties;
import com.shree.mapper.FareMapper;
import com.shree.model.Fare;
import com.shree.payload.request.FareCalculationRequest;
import com.shree.payload.request.FareRequest;
import com.shree.payload.response.FareBreakdownResponse;
import com.shree.payload.response.FareResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class FareServiceImpl implements FareService {

    private static final int MONEY_SCALE = 2;

    private final FareRepository fareRepository;
    private final FareProperties fareProperties;

    @Override
    @Transactional
    public FareResponse createOrUpdateFare(FareRequest request) {
        Fare fare = fareRepository.findByFlightIdAndSeatClass(request.getFlightId(), request.getSeatClass())
                .orElseGet(() -> Fare.builder()
                        .flightId(request.getFlightId())
                        .seatClass(request.getSeatClass())
                        .build());

        fare.setBaseFare(request.getBaseFare());
        return FareMapper.toResponse(fareRepository.save(fare));
    }

    @Override
    public FareResponse getFare(Long flightId, com.shree.enums.SeatClass seatClass) throws Exception {
        return fareRepository.findByFlightIdAndSeatClass(flightId, seatClass)
                .map(FareMapper::toResponse)
                .orElseThrow(() -> new Exception("Fare not set for flight " + flightId + " in class " + seatClass));
    }

    @Override
    public FareBreakdownResponse calculate(FareCalculationRequest request) throws Exception {
        Fare fare = fareRepository.findByFlightIdAndSeatClass(request.getFlightId(), request.getSeatClass())
                .orElseThrow(() -> new Exception("Fare not set for flight " + request.getFlightId() + " in class " + request.getSeatClass()));

        BigDecimal baseFarePerPassenger = fare.getBaseFare();
        BigDecimal taxesPerPassenger = baseFarePerPassenger
                .multiply(fareProperties.getTaxRatePercent())
                .divide(BigDecimal.valueOf(100), MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal totalPerPassenger = baseFarePerPassenger.add(taxesPerPassenger).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal totalAmount = totalPerPassenger.multiply(BigDecimal.valueOf(request.getPassengerCount()))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return FareBreakdownResponse.builder()
                .flightId(request.getFlightId())
                .seatClass(request.getSeatClass())
                .passengerCount(request.getPassengerCount())
                .baseFarePerPassenger(baseFarePerPassenger.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                .taxesPerPassenger(taxesPerPassenger)
                .totalPerPassenger(totalPerPassenger)
                .totalAmount(totalAmount)
                .build();
    }
}
