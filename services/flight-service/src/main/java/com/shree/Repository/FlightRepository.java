package com.shree.Repository;

import com.shree.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long>, JpaSpecificationExecutor<Flight> {
    boolean existsByFlightNumber(String flightNumber);

    // Added for the external-flight-data sync job, so it can decide
    // create vs update by flight number instead of always inserting.
    Optional<Flight> findByFlightNumber(String flightNumber);
}
