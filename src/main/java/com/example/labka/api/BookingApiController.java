package com.example.labka.api;

import com.example.labka.api.dto.BookingRequest;
import com.example.labka.hotel.Booking;
import com.example.labka.hotel.BookingDao;
import com.example.labka.hotel.Room;
import com.example.labka.hotel.RoomDao;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingApiController {
    private final BookingDao bookingDao = new BookingDao();
    private final RoomDao roomDao = new RoomDao();

    @GetMapping
    public ResponseEntity<?> all() {
        return ResponseEntity.ok(bookingDao.findAll());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody BookingRequest request) {
        try {
            Booking booking = buildBooking(request);
            String error = validateBooking(booking, 0);
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("error", error));
            }
            bookingDao.create(booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(booking));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody BookingRequest request) {
        Booking existing = bookingDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Booking not found."));
        }

        try {
            Booking booking = buildBooking(request);
            booking.setId(id);
            String error = validateBooking(booking, id);
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("error", error));
            }
            bookingDao.update(booking);
            return ResponseEntity.ok(toResponse(booking));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        Booking existing = bookingDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Booking not found."));
        }
        bookingDao.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Booking buildBooking(BookingRequest request) {
        Room room = roomDao.findById(request.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Room not found.");
        }
        if (room.getPricePerDay() == null || room.getPricePerDay().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Room day price is not set.");
        }

        BigDecimal paidAmount = BigDecimal.valueOf(request.getPaidAmount());
        BigDecimal[] result = paidAmount.divideAndRemainder(room.getPricePerDay());
        if (result[1].compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Payment must be multiple of day price.");
        }

        long days;
        try {
            days = result[0].longValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Invalid day count from payment.");
        }
        if (days <= 0) {
            throw new IllegalArgumentException("Payment should be for at least 1 day.");
        }

        LocalDate checkOut = request.getCheckIn().plusDays(days);
        return new Booking(0, request.getRoomId(), request.getGuestIds(), request.getCheckIn(), checkOut);
    }

    private String validateBooking(Booking booking, int ignoreId) {
        if (booking.getGuestIds() == null || booking.getGuestIds().isEmpty()) {
            return "Select at least one guest.";
        }
        if (!booking.getCheckOut().isAfter(booking.getCheckIn())) {
            return "Check-out date must be after check-in date.";
        }
        if (bookingDao.hasConflict(booking, ignoreId)) {
            return "Room is already booked for selected dates.";
        }
        return null;
    }

    private Map<String, Object> toResponse(Booking booking) {
        Room room = roomDao.findById(booking.getRoomId());
        long days = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
        BigDecimal totalPrice = BigDecimal.ZERO;
        if (room != null && room.getPricePerDay() != null && days > 0) {
            totalPrice = room.getPricePerDay().multiply(BigDecimal.valueOf(days));
        }

        return Map.of(
                "id", booking.getId(),
                "roomId", booking.getRoomId(),
                "guestIds", booking.getGuestIds(),
                "checkIn", booking.getCheckIn(),
                "checkOut", booking.getCheckOut(),
                "days", days,
                "totalPrice", totalPrice
        );
    }
}
