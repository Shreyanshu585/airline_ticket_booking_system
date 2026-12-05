package com.shree.Controller;

import com.shree.Service.BookingService;
import com.shree.payload.request.BookingRequest;
import com.shree.payload.response.ApiResponse;
import com.shree.payload.response.BookingResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(@RequestHeader("X-User-Id") Long userId,
                                                   @Valid @RequestBody BookingRequest request) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(userId, request));
    }

    @GetMapping("/{pnr}")
    public ResponseEntity<BookingResponse> getByPnr(@PathVariable String pnr) throws Exception {
        return ResponseEntity.ok(bookingService.getByPnr(pnr));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getBookingsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getBookingsForUser(userId));
    }

    @PostMapping("/{pnr}/cancel")
    public ResponseEntity<ApiResponse> cancel(@PathVariable String pnr) throws Exception {
        bookingService.cancelBooking(pnr);
        return ResponseEntity.ok(new ApiResponse("Booking cancelled successfully"));
    }
}
