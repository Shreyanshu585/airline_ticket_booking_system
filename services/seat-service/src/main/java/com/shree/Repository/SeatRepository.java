package com.shree.Repository;

import com.shree.enums.SeatStatus;
import com.shree.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByFlightId(Long flightId);
    List<Seat> findByFlightIdAndStatus(Long flightId, SeatStatus status);
    Optional<Seat> findByFlightIdAndSeatNumber(Long flightId, String seatNumber);
    List<Seat> findByFlightIdAndSeatNumberIn(Long flightId, List<String> seatNumbers);
    boolean existsByFlightId(Long flightId);
}
