package com.shree.Repository;

import com.shree.enums.FlightStatus;
import com.shree.model.Flight;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public final class FlightSpecification {

    private FlightSpecification() {}

    public static Specification<Flight> search(Long originAirportId, Long destinationAirportId,
                                                LocalDate departureDate, Long airlineId, FlightStatus status) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (originAirportId != null) {
                predicates.add(cb.equal(root.get("originAirportId"), originAirportId));
            }
            if (destinationAirportId != null) {
                predicates.add(cb.equal(root.get("destinationAirportId"), destinationAirportId));
            }
            if (departureDate != null) {
                Instant startOfDay = departureDate.atStartOfDay(ZoneOffset.UTC).toInstant();
                Instant endOfDay = departureDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
                predicates.add(cb.between(root.get("departureTime"), startOfDay, endOfDay));
            }
            if (airlineId != null) {
                predicates.add(cb.equal(root.get("airlineId"), airlineId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
