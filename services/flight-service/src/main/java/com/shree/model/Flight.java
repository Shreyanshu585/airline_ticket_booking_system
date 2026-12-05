package com.shree.model;

import com.shree.enums.FlightStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String flightNumber;

    // Kept as plain foreign-key ids rather than @ManyToOne JPA relations on
    // purpose - airline-core-service and location-service each own their
    // own database (Database-per-Service), so this service cannot have a
    // live JPA association across a schema boundary. Validity is checked
    // via Feign calls at creation/update time instead (see FlightServiceImpl).
    @Column(nullable = false)
    private Long airlineId;

    @Column(nullable = false)
    private Long aircraftId;

    @Column(nullable = false)
    private Long originAirportId;

    @Column(nullable = false)
    private Long destinationAirportId;

    @Column(nullable = false)
    private Instant departureTime;

    @Column(nullable = false)
    private Instant arrivalTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private FlightStatus status = FlightStatus.SCHEDULED;
}
