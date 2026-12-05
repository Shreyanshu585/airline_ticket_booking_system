package com.shree.model;

import com.shree.embeddable.Support;
import com.shree.enums.AirlineStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Airline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true , nullable = false)
    private String iataCode;

    @Column(unique = true , nullable = false)
    private String icaoCode;

    @Column (nullable = false)
    private String name;
    private String alias;
    private String logoUrl;
    private String website;
    @Enumerated(EnumType.STRING)
    private AirlineStatus status = AirlineStatus.ACTIVE;
    @Column( nullable = false)
    private Long ownerId;
    private String alliance;

    private Long headQuartersCityId;
    @Embedded
    private Support support;
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;



}





