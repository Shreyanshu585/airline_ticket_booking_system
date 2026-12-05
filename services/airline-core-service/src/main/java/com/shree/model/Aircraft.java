package com.shree.model;

import com.shree.enums.AircraftStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true , nullable = false)
    private String code;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false,length = 50)
    private String manufacturer;
    private  Integer rangeKm;
    @Column(nullable = false)
    private  Integer seatingCapacity;
    @Column(name = "economy_seats")
    private Integer economySeats = 0;
    @Column(name = "premium_economy_seats")
    private Integer premiumEconomySeats=0;
    @Column(name = "business_seats")
    private Integer businessSeats = 0;
    @Column(name = "first_class_seats")
    private Integer firstClassSeats = 0 ;

    @Column(name = "cruising_speed_kmh")
    private Integer cruisingSpeedKmh;
    @Column(name ="year_of_manufacture")
    private Integer yearOfManufacture;
    private Integer maxAltitudeFt;
    private LocalDate registrationDate;


    @Enumerated(EnumType.STRING)
    @Column(name = "status" , nullable = false , length = 20 )
    private AircraftStatus status = AircraftStatus.ACTIVE;



    private Boolean isAvailable = true ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airline_id")
    private Airline airline ;

    private Long currentAirportId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    private LocalDate nextMaintenanceDate;

    public Integer getTotalSeats(){
        return economySeats+ premiumEconomySeats+ businessSeats+ firstClassSeats;
    }


    public boolean  isOperational(){
        return AircraftStatus.ACTIVE.equals(status)
                && Boolean.TRUE.equals(isAvailable);
    }


    public boolean requiresMaintenance(){
        return nextMaintenanceDate != null
                && nextMaintenanceDate.isBefore(LocalDate.now().plusWeeks(2));
    }




}
