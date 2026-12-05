package com.shree.mapper;

import com.shree.model.Booking;
import com.shree.model.BookingPassenger;
import com.shree.payload.response.BookingResponse;
import com.shree.payload.response.PassengerResponse;

public class BookingMapper {

    public static BookingResponse toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }
        return BookingResponse.builder()
                .id(booking.getId())
                .pnr(booking.getPnr())
                .userId(booking.getUserId())
                .flightId(booking.getFlightId())
                .seatClass(booking.getSeatClass())
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .passengers(booking.getPassengers().stream().map(BookingMapper::toResponse).toList())
                .createdAt(booking.getCreatedAt())
                .build();
    }

    public static PassengerResponse toResponse(BookingPassenger passenger) {
        if (passenger == null) {
            return null;
        }
        return PassengerResponse.builder()
                .firstName(passenger.getFirstName())
                .lastName(passenger.getLastName())
                .passportNumber(passenger.getPassportNumber())
                .seatNumber(passenger.getSeatNumber())
                .build();
    }
}
