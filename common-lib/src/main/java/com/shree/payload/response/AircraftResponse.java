package com.shree.payload.response;

import com.shree.enums.AircraftStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AircraftResponse {

    private Long id;
    private String code;
    private String aircraftCode;
    private String model;
    private String manufacturer;
    private Integer yearOfManufacture;
    private LocalDate registrationDate;

    // Seating configuration
    private Integer seatingCapacity;
    private Integer economySeats;
    private Integer premiumEconomySeats;
    private Integer businessSeats;
    private Integer firstClassSeats;

    // Performance metrics
    private Integer rangeKm;
    private Integer cruisingSpeedKmh;
    private Integer maxAltitudeFt;

    // Maintenance and availability
    private LocalDate nextMaintenanceDate;
    private AircraftStatus status;
    private Boolean isAvailable;

    // Airline details
    private Long airlineId;
    private String airlineName;
    private String airlineIataCode;



    // Current airport information
    private Long currentAirportId;
    private Long currentAirportCityId;
    private String currentAirportCode;
    private String currentAirportName;

    // Seating and operational status
    private Integer totalSeats;
    private Boolean requiresMaintenance;
    private Boolean isOperational;

    // Audit timestamps
    private Instant createdAt;
    private Instant updatedAt;


}
