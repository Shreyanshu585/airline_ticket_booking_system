package com.shree.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Settings for the automatic seat-map + fare setup that runs whenever a flight
 * is created (by hand or by the AviationStack sync). Everything has a default,
 * so nothing has to be added to application.yml - override only what you want.
 *
 * Fare model (INR): economy fare = baseCharge + ratePerKm x distance, never below
 * minimumFare. The other cabins are the economy fare times a multiplier.
 */
@Component
@ConfigurationProperties(prefix = "auto-setup")
@Data
public class AutoSetupProperties {
    /** Master switch for the automatic hook on create/update. The manual endpoints still work when false. */
    private boolean enabled = true;

    /** Used when the aircraft has no cabin layout and no seating capacity. */
    private int defaultEconomySeats = 150;

    private double baseCharge = 1500;
    private double ratePerKm = 3.5;
    private double minimumFare = 1999;
    /** Economy fare used when an airport has no coordinates, so distance is unknown. */
    private double fallbackEconomyFare = 5000;

    private double premiumEconomyMultiplier = 1.6;
    private double businessMultiplier = 3.0;
    private double firstClassMultiplier = 5.0;
}
