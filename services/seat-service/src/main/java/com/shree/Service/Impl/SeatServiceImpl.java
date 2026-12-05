package com.shree.Service.Impl;

import com.shree.Repository.SeatRepository;
import com.shree.Service.SeatLockService;
import com.shree.Service.SeatService;
import com.shree.enums.SeatClass;
import com.shree.enums.SeatStatus;
import com.shree.mapper.SeatMapper;
import com.shree.model.Seat;
import com.shree.payload.request.SeatLockRequest;
import com.shree.payload.response.SeatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private static final int SEATS_PER_ROW = 6;
    private static final char[] ROW_LETTERS = {'A', 'B', 'C', 'D', 'E', 'F'};

    private final SeatRepository seatRepository;
    private final SeatLockService seatLockService;

    @Override
    @Transactional
    public List<SeatResponse> generateSeatMap(Long flightId, int economySeats, int premiumEconomySeats,
                                               int businessSeats, int firstClassSeats) throws Exception {
        if (seatRepository.existsByFlightId(flightId)) {
            throw new Exception("Seat map already exists for flight id: " + flightId);
        }

        List<Seat> seats = new ArrayList<>();
        int rowCounter = generateClassSeats(seats, flightId, SeatClass.FIRST, firstClassSeats, 1);
        rowCounter = generateClassSeats(seats, flightId, SeatClass.BUSINESS, businessSeats, rowCounter);
        rowCounter = generateClassSeats(seats, flightId, SeatClass.PREMIUM_ECONOMY, premiumEconomySeats, rowCounter);
        generateClassSeats(seats, flightId, SeatClass.ECONOMY, economySeats, rowCounter);

        List<Seat> saved = seatRepository.saveAll(seats);
        return saved.stream().map(SeatMapper::toResponse).toList();
    }

    /** Lays out seats row-by-row (A-F, 6 per row) for one cabin class, starting at startRow. Returns the next free row number. */
    private int generateClassSeats(List<Seat> seats, Long flightId, SeatClass seatClass, int count, int startRow) {
        int row = startRow;
        int placed = 0;
        while (placed < count) {
            for (char letter : ROW_LETTERS) {
                if (placed >= count) break;
                seats.add(Seat.builder()
                        .flightId(flightId)
                        .seatNumber(row + String.valueOf(letter))
                        .seatClass(seatClass)
                        .status(SeatStatus.AVAILABLE)
                        .build());
                placed++;
            }
            row++;
        }
        return row;
    }

    @Override
    public List<SeatResponse> getSeatMap(Long flightId) {
        return seatRepository.findByFlightId(flightId).stream().map(SeatMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void lockSeats(SeatLockRequest request) throws Exception {
        List<Seat> seats = seatRepository.findByFlightIdAndSeatNumberIn(request.getFlightId(), request.getSeatNumbers());
        if (seats.size() != request.getSeatNumbers().size()) {
            throw new Exception("One or more requested seats were not found for this flight");
        }
        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new Exception("Seat " + seat.getSeatNumber() + " is already booked");
            }
        }
        // Redis SETNX is the real concurrency guard here - see SeatLockService.
        seatLockService.lockSeats(request.getFlightId(), request.getSeatNumbers(), request.getLockOwnerToken());
    }

    @Override
    public void unlockSeats(SeatLockRequest request) {
        seatLockService.unlockSeats(request.getFlightId(), request.getSeatNumbers(), request.getLockOwnerToken());
    }

    @Override
    @Transactional
    public void confirmReservation(Long flightId, List<String> seatNumbers, String lockOwnerToken) throws Exception {
        if (!seatLockService.ownsAll(flightId, seatNumbers, lockOwnerToken)) {
            throw new Exception("Seat lock has expired or was released - cannot confirm reservation");
        }
        List<Seat> seats = seatRepository.findByFlightIdAndSeatNumberIn(flightId, seatNumbers);
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.BOOKED);
        }
        seatRepository.saveAll(seats);
        seatLockService.unlockSeats(flightId, seatNumbers, lockOwnerToken);
    }

    @Override
    @Transactional
    public void releaseReservation(Long flightId, List<String> seatNumbers) {
        List<Seat> seats = seatRepository.findByFlightIdAndSeatNumberIn(flightId, seatNumbers);
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.AVAILABLE);
        }
        seatRepository.saveAll(seats);
    }
}
