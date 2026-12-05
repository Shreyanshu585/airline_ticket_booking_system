package com.shree.provisioning;

import com.shree.Repository.FlightRepository;
import com.shree.client.AirlineCoreServiceClient;
import com.shree.client.FareServiceClient;
import com.shree.client.LocationServiceClient;
import com.shree.client.SeatServiceClient;
import com.shree.config.AutoSetupProperties;
import com.shree.enums.FlightStatus;
import com.shree.enums.SeatClass;
import com.shree.model.Flight;
import com.shree.payload.request.FareRequest;
import com.shree.payload.request.GenerateSeatMapRequest;
import com.shree.payload.response.AircraftResponse;
import com.shree.payload.response.AirportResponse;
import com.shree.payload.response.SeatResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Makes a flight bookable without anyone clicking through Seats & fares.
 *
 *  - Seat map: generated from the aircraft's cabin counts (seat-service).
 *  - Fares: one per cabin that has seats, priced from the route distance (fare-service).
 *
 * Safe to run any number of times: an existing seat map is never regenerated and an
 * existing fare is never overwritten, so anything an admin set by hand is kept.
 * Nothing here throws - problems are logged and returned, so a seat-service hiccup
 * can never make "create flight" fail. Re-running later (or the "Set up all flights"
 * button) finishes whatever was missed.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FlightProvisioningService {

    private final FlightRepository flightRepository;
    private final AirlineCoreServiceClient airlineCoreServiceClient;
    private final LocationServiceClient locationServiceClient;
    private final SeatServiceClient seatServiceClient;
    private final FareServiceClient fareServiceClient;
    private final AutoSetupProperties props;

    public record Result(Long flightId, String flightNumber, String seatMap, int faresCreated, int faresKept, List<String> problems) {
        /** Something was created and nothing went wrong. */
        public boolean changed() {
            return problems.isEmpty() && ("CREATED".equals(seatMap) || faresCreated > 0);
        }
        public boolean complete() {
            return problems.isEmpty();
        }
    }

    public record BatchResult(int checked, int setUp, int alreadyComplete, int failed, List<Result> problems) {}

    /** Sets up one flight by id. */
    public Result provision(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElse(null);
        if (flight == null) {
            return new Result(flightId, null, "FAILED", 0, 0, List.of("Flight not found with id: " + flightId));
        }
        return provision(flight, new HashMap<>(), new HashMap<>());
    }

    /** Sets up every upcoming, still-bookable flight that is missing a seat map or fares. */
    public BatchResult provisionMissing(Long airlineId) {
        Instant now = Instant.now();
        Map<Long, AircraftResponse> aircraftCache = new HashMap<>();
        Map<Long, AirportResponse> airportCache = new HashMap<>();
        int checked = 0, setUp = 0, complete = 0, failed = 0;
        List<Result> problems = new ArrayList<>();

        for (Flight flight : flightRepository.findAll()) {
            if (airlineId != null && !airlineId.equals(flight.getAirlineId())) continue;
            if (!isBookable(flight) || (flight.getDepartureTime() != null && flight.getDepartureTime().isBefore(now))) continue;
            checked++;
            Result r = provision(flight, aircraftCache, airportCache);
            if (!r.complete()) {
                failed++;
                if (problems.size() < 50) problems.add(r);
            } else if (r.changed()) {
                setUp++;
            } else {
                complete++;
            }
        }
        log.info("Auto-setup sweep: checked={}, setUp={}, alreadyComplete={}, failed={}", checked, setUp, complete, failed);
        return new BatchResult(checked, setUp, complete, failed, problems);
    }

    // ------------------------------------------------------------------

    private Result provision(Flight flight, Map<Long, AircraftResponse> aircraftCache, Map<Long, AirportResponse> airportCache) {
        List<String> problems = new ArrayList<>();
        Long id = flight.getId();

        // ---- 1. seat map -------------------------------------------------
        String seatMapState;
        EnumMap<SeatClass, Integer> seatsByClass = new EnumMap<>(SeatClass.class);
        try {
            List<SeatResponse> existing = seatServiceClient.getSeatMap(id);
            if (existing != null && !existing.isEmpty()) {
                seatMapState = "EXISTS";
                for (SeatResponse s : existing) seatsByClass.merge(s.getSeatClass(), 1, Integer::sum);
            } else {
                SeatLayout layout = layoutFor(flight, aircraftCache);
                seatServiceClient.generateSeatMap(GenerateSeatMapRequest.builder()
                        .flightId(id)
                        .economySeats(layout.economy())
                        .premiumEconomySeats(layout.premiumEconomy())
                        .businessSeats(layout.business())
                        .firstClassSeats(layout.first())
                        .build());
                seatMapState = "CREATED";
                if (layout.economy() > 0) seatsByClass.put(SeatClass.ECONOMY, layout.economy());
                if (layout.premiumEconomy() > 0) seatsByClass.put(SeatClass.PREMIUM_ECONOMY, layout.premiumEconomy());
                if (layout.business() > 0) seatsByClass.put(SeatClass.BUSINESS, layout.business());
                if (layout.first() > 0) seatsByClass.put(SeatClass.FIRST, layout.first());
            }
        } catch (Exception e) {
            seatMapState = "FAILED";
            problems.add("Seat map: " + describe(e));
            log.warn("Auto-setup: seat map for flight {} failed - {}", id, describe(e));
        }

        // ---- 2. fares ----------------------------------------------------
        int created = 0, kept = 0;
        if (!seatsByClass.isEmpty()) {
            Double distanceKm = distanceKm(flight, airportCache);
            for (SeatClass cls : seatsByClass.keySet()) {
                try {
                    fareServiceClient.getFare(id, cls);
                    kept++; // already has a fare - never overwrite it
                } catch (FeignException.NotFound notSet) {
                    try {
                        fareServiceClient.saveFare(FareRequest.builder()
                                .flightId(id)
                                .seatClass(cls)
                                .baseFare(FarePlanner.fareFor(cls, distanceKm, props))
                                .build());
                        created++;
                    } catch (Exception e) {
                        problems.add("Fare " + cls + ": " + describe(e));
                        log.warn("Auto-setup: {} fare for flight {} failed - {}", cls, id, describe(e));
                    }
                } catch (Exception e) {
                    problems.add("Fare " + cls + ": " + describe(e));
                    log.warn("Auto-setup: could not check {} fare for flight {} - {}", cls, id, describe(e));
                }
            }
        }

        if (problems.isEmpty() && ("CREATED".equals(seatMapState) || created > 0)) {
            log.info("Auto-setup: flight {} ready (seat map {}, {} fare(s) created, {} kept)", flight.getFlightNumber(), seatMapState, created, kept);
        }
        return new Result(id, flight.getFlightNumber(), seatMapState, created, kept, problems);
    }

    private SeatLayout layoutFor(Flight flight, Map<Long, AircraftResponse> cache) {
        AircraftResponse a = null;
        try {
            a = cache.computeIfAbsent(flight.getAircraftId(), airlineCoreServiceClient::getAircraftById);
        } catch (Exception e) {
            log.warn("Auto-setup: could not read aircraft {} - using the default layout ({})", flight.getAircraftId(), describe(e));
        }
        if (a == null) {
            return SeatLayout.fromAircraft(null, null, null, null, null, props.getDefaultEconomySeats());
        }
        return SeatLayout.fromAircraft(a.getEconomySeats(), a.getPremiumEconomySeats(), a.getBusinessSeats(),
                a.getFirstClassSeats(), a.getSeatingCapacity(), props.getDefaultEconomySeats());
    }

    /** Distance between the two airports, or null when either has no coordinates. */
    private Double distanceKm(Flight flight, Map<Long, AirportResponse> cache) {
        try {
            AirportResponse from = cache.computeIfAbsent(flight.getOriginAirportId(), locationServiceClient::getAirportById);
            AirportResponse to = cache.computeIfAbsent(flight.getDestinationAirportId(), locationServiceClient::getAirportById);
            if (from == null || to == null || from.getGeoCode() == null || to.getGeoCode() == null) return null;
            Double lat1 = from.getGeoCode().getLatitude();
            Double lon1 = from.getGeoCode().getLongitude();
            Double lat2 = to.getGeoCode().getLatitude();
            Double lon2 = to.getGeoCode().getLongitude();
            if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) return null;
            return FarePlanner.haversineKm(lat1, lon1, lat2, lon2);
        } catch (Exception e) {
            log.warn("Auto-setup: could not read airports for flight {} - using the fallback fare ({})", flight.getId(), describe(e));
            return null;
        }
    }

    private static boolean isBookable(Flight flight) {
        FlightStatus s = flight.getStatus();
        return s == null || s == FlightStatus.SCHEDULED || s == FlightStatus.DELAYED;
    }

    private static String describe(Exception e) {
        String m = e.getMessage();
        return (m == null || m.isBlank()) ? e.getClass().getSimpleName() : m;
    }
}
