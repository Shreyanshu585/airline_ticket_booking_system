package com.shree.Service.Impl;

import com.shree.Repository.BookingRepository;
import com.shree.Service.BookingService;
import com.shree.client.FareServiceClient;
import com.shree.client.FlightServiceClient;
import com.shree.client.PaymentServiceClient;
import com.shree.client.SeatServiceClient;
import com.shree.enums.BookingStatus;
import com.shree.enums.FlightStatus;
import com.shree.mapper.BookingMapper;
import com.shree.model.Booking;
import com.shree.model.BookingPassenger;
import com.shree.payload.request.*;
import com.shree.payload.response.*;
import com.shree.util.PnrGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Orchestrates the booking flow by choreography, not a Saga orchestrator:
 * this service calls flight/seat/fare/payment services directly (via
 * OpenFeign) in sequence, and if a step after seat-locking fails, THIS
 * method's own catch block releases the seat lock it acquired earlier -
 * there is no separate saga coordinator tracking compensating actions.
 * That's a deliberate, reasonable choice for a workflow this size (4
 * synchronous steps, one owning service); it's the kind of thing that
 * would need revisiting if the flow grew substantially more complex.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PnrGenerator pnrGenerator;

    private final FlightServiceClient flightServiceClient;
    private final SeatServiceClient seatServiceClient;
    private final FareServiceClient fareServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) throws Exception {
        // 1. Validate the flight exists and is actually bookable.
        FlightResponse flight = flightServiceClient.getFlightById(request.getFlightId());
        if (flight == null) {
            throw new Exception("Flight not found: " + request.getFlightId());
        }
        if (flight.getStatus() == FlightStatus.CANCELLED || flight.getStatus() == FlightStatus.DEPARTED
                || flight.getStatus() == FlightStatus.ARRIVED) {
            throw new Exception("This flight can no longer be booked (status: " + flight.getStatus() + ")");
        }

        List<String> seatNumbers = request.getPassengers().stream().map(PassengerRequest::getSeatNumber).toList();
        String pnr = pnrGenerator.generate();

        // 2. Lock the requested seats - all or nothing, guarded atomically
        //    by seat-service's Redis SETNX.
        seatServiceClient.lockSeats(SeatLockRequest.builder()
                .flightId(request.getFlightId()).seatNumbers(seatNumbers).lockOwnerToken(pnr).build());

        try {
            // 3. Price the fare.
            FareBreakdownResponse fare = fareServiceClient.calculate(FareCalculationRequest.builder()
                    .flightId(request.getFlightId())
                    .seatClass(request.getSeatClass())
                    .passengerCount(request.getPassengers().size())
                    .build());
            if (fare == null) {
                throw new Exception("Unable to calculate fare for this flight");
            }

            // 4. Persist the booking as PAYMENT_PENDING.
            Booking booking = Booking.builder()
                    .pnr(pnr)
                    .userId(userId)
                    .flightId(request.getFlightId())
                    .seatClass(request.getSeatClass())
                    .status(BookingStatus.PAYMENT_PENDING)
                    .totalAmount(fare.getTotalAmount())
                    .seatLockToken(pnr)
                    .build();

            for (PassengerRequest p : request.getPassengers()) {
                booking.addPassenger(BookingPassenger.builder()
                        .firstName(p.getFirstName())
                        .lastName(p.getLastName())
                        .passportNumber(p.getPassportNumber())
                        .seatNumber(p.getSeatNumber())
                        .build());
            }
            booking = bookingRepository.save(booking);

            // 5. Open a payment order for the priced total.
            PaymentOrderResponse order = paymentServiceClient.createOrder(PaymentOrderRequest.builder()
                    .pnr(pnr).bookingId(booking.getId()).userId(userId).amount(fare.getTotalAmount()).build());
            if (order == null) {
                throw new Exception("Unable to initiate payment for this booking");
            }

            BookingResponse response = BookingMapper.toResponse(booking);
            response.setPaymentReference(order.getProviderReference());
            return response;

        } catch (Exception ex) {
            // Compensation lives right here, next to the step it undoes -
            // no separate orchestrator needed for a flow this size.
            seatServiceClient.unlockSeats(SeatLockRequest.builder()
                    .flightId(request.getFlightId()).seatNumbers(seatNumbers).lockOwnerToken(pnr).build());
            throw ex;
        }
    }

    @Override
    public BookingResponse getByPnr(String pnr) throws Exception {
        return BookingMapper.toResponse(findByPnr(pnr));
    }

    @Override
    public List<BookingResponse> getBookingsForUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BookingMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public BookingResponse confirmPayment(String pnr, String paymentReference) throws Exception {
        Booking booking = findByPnr(pnr);
        if (booking.getStatus() != BookingStatus.PAYMENT_PENDING) {
            throw new Exception("Booking is not awaiting payment (current status: " + booking.getStatus() + ")");
        }

        List<String> seatNumbers = booking.getPassengers().stream().map(BookingPassenger::getSeatNumber).toList();

        try {
            seatServiceClient.reserveSeats(SeatReserveRequest.builder()
                    .flightId(booking.getFlightId()).seatNumbers(seatNumbers).lockOwnerToken(booking.getSeatLockToken()).build());
        } catch (Exception e) {
            booking.setStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            throw new Exception("Seat lock expired before payment could be confirmed");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking = bookingRepository.save(booking);
        log.info("Booking {} confirmed (payment ref {})", pnr, paymentReference);
        return BookingMapper.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse failPayment(String pnr, String reason) throws Exception {
        Booking booking = findByPnr(pnr);
        List<String> seatNumbers = booking.getPassengers().stream().map(BookingPassenger::getSeatNumber).toList();

        seatServiceClient.unlockSeats(SeatLockRequest.builder()
                .flightId(booking.getFlightId()).seatNumbers(seatNumbers).lockOwnerToken(booking.getSeatLockToken()).build());

        booking.setStatus(BookingStatus.FAILED);
        booking = bookingRepository.save(booking);
        log.info("Booking {} marked FAILED: {}", pnr, reason);
        return BookingMapper.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(String pnr) throws Exception {
        Booking booking = findByPnr(pnr);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new Exception("Booking is already cancelled");
        }

        List<String> seatNumbers = booking.getPassengers().stream().map(BookingPassenger::getSeatNumber).toList();

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            seatServiceClient.releaseSeats(SeatReleaseRequest.builder()
                    .flightId(booking.getFlightId()).seatNumbers(seatNumbers).build());
        } else {
            seatServiceClient.unlockSeats(SeatLockRequest.builder()
                    .flightId(booking.getFlightId()).seatNumbers(seatNumbers).lockOwnerToken(booking.getSeatLockToken()).build());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return BookingMapper.toResponse(bookingRepository.save(booking));
    }

    private Booking findByPnr(String pnr) throws Exception {
        return bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new Exception("Booking not found with PNR: " + pnr));
    }
}
