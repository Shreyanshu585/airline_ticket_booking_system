package com.shree.provisioning;

import com.shree.config.AutoSetupProperties;
import com.shree.enums.SeatClass;

import java.math.BigDecimal;

/**
 * Pure pricing helpers (no Spring, no network) so the numbers are easy to test.
 */
public final class FarePlanner {

    private static final double EARTH_RADIUS_KM = 6371.0088;
    private static final long ROUND_TO = 50; // fares come out as tidy multiples of 50

    private FarePlanner() {}

    /** Great-circle distance in km between two latitude/longitude points. */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    /** Economy fare for a route. distanceKm may be null when coordinates are unknown. */
    public static double economyFare(Double distanceKm, AutoSetupProperties p) {
        double fare = (distanceKm == null || distanceKm <= 0)
                ? p.getFallbackEconomyFare()
                : p.getBaseCharge() + p.getRatePerKm() * distanceKm;
        return Math.max(fare, p.getMinimumFare());
    }

    /** Base fare (per passenger, before taxes) for one cabin. */
    public static BigDecimal fareFor(SeatClass seatClass, Double distanceKm, AutoSetupProperties p) {
        double multiplier;
        switch (seatClass) {
            case PREMIUM_ECONOMY: multiplier = p.getPremiumEconomyMultiplier(); break;
            case BUSINESS:        multiplier = p.getBusinessMultiplier(); break;
            case FIRST:           multiplier = p.getFirstClassMultiplier(); break;
            default:              multiplier = 1.0; break;
        }
        long rounded = Math.round(economyFare(distanceKm, p) * multiplier / ROUND_TO) * ROUND_TO;
        return BigDecimal.valueOf(Math.max(rounded, ROUND_TO));
    }
}
