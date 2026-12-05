package com.shree.payload.request;

import com.shree.enums.AircraftStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AircraftRequest {

    @NotBlank(message = "Aircraft code is required")
    private String code;
    @NotBlank(message = "Aircraft model is required")
    private String model;
    @NotBlank(message = "manufacturer is required")
    private String manufacturer;
    @NotNull(message = "seating capacity is required")
    @Positive(message= " Seating capacity must be positive")
    private Integer seatingCapacity;

    @Positive(message = "Economy seats must be positive")
    private Integer economySeats;
    @Positive(message = "Premium seats must be positive")
    private  Integer premiumEconomySeats;
    @Positive(message = "Business seats must be positive")
    private  Integer businessSeats;
    @Positive(message = "First class seats must be positive")
    private  Integer firstClassSeats;
    @Positive(message = "Range must be positive")
    private  Integer rangeKm;
    @Positive(message = "Cruising speed must be positive")
    private  Integer cruisingSpeedKmh;

    @Positive(message = "Maximum altitude must be positive")
    private Integer maxAltitudeFt;

    @Positive(message = "Year of manufacturer must be positive")
    private Integer yearOfManufacture;

    private LocalDate registrationDate;
    private LocalDate nextMaintenanceDate;

    @NotNull(message = "Status is required")
    private AircraftStatus status;

    @NotNull(message = "Availability status is required")
    private Boolean isAvailable ;

    private Long currentAirportId;


}
