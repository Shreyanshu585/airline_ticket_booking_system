package com.shree.Repository;

import com.shree.model.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {

    // Was previously typed to return List<AircraftResponse> directly from
    // the repository, which does not compile against AircraftMapper's
    // toResponse(Aircraft) signature used at the call site - repositories
    // return entities; mapping to a response DTO happens in the service
    // layer, matching every other repository in this project.
    List<Aircraft> findByAirlineId(Long airlineId);

    Optional<Aircraft> findByCode(String code);

    // Was "existByCode" - not a valid Spring Data derived-query prefix
    // (only "exists" + "By" is recognized), which throws a
    // PropertyReferenceException at application startup.
    boolean existsByCode(String code);
}
