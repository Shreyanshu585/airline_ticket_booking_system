package com.shree.Repository;

import com.shree.enums.SeatClass;
import com.shree.model.Fare;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FareRepository extends JpaRepository<Fare, Long> {
    Optional<Fare> findByFlightIdAndSeatClass(Long flightId, SeatClass seatClass);
}
