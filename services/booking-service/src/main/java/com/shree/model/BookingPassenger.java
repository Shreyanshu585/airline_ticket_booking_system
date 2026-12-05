package com.shree.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A snapshot taken at booking time, not a live reference to any reusable
 * passenger record - so an already-issued PNR never silently changes if
 * some other record is edited later. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class BookingPassenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String passportNumber;

    @Column(nullable = false)
    private String seatNumber;
}
