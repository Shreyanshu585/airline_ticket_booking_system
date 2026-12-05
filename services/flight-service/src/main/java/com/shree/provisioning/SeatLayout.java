package com.shree.provisioning;

/**
 * How many seats each cabin gets on a flight, taken from the aircraft.
 */
public record SeatLayout(int economy, int premiumEconomy, int business, int first) {

    public int total() {
        return economy + premiumEconomy + business + first;
    }

    /**
     * Uses the aircraft's own cabin counts. If it has none, every seat goes to
     * economy: first its seating capacity, otherwise the supplied default.
     * Any argument may be null (aircraft fields are optional).
     */
    public static SeatLayout fromAircraft(Integer economy, Integer premiumEconomy, Integer business,
                                          Integer first, Integer seatingCapacity, int defaultEconomySeats) {
        int e = positive(economy);
        int p = positive(premiumEconomy);
        int b = positive(business);
        int f = positive(first);
        if (e + p + b + f == 0) {
            int capacity = positive(seatingCapacity);
            e = capacity > 0 ? capacity : Math.max(defaultEconomySeats, 1);
        }
        return new SeatLayout(e, p, b, f);
    }

    private static int positive(Integer v) {
        return v == null || v < 0 ? 0 : v;
    }
}
