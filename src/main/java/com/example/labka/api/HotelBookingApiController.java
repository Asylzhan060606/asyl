package com.example.labka.api;

import com.example.labka.api.dto.HotelBookingRequest;
import com.example.labka.api.dto.HotelQuoteRequest;
import com.example.labka.booking.BookingQuote;
import com.example.labka.booking.HotelBookingService;
import com.example.labka.model.HotelBooking;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/hotel-bookings")
public class HotelBookingApiController {
    private final HotelBookingService bookingService;

    public HotelBookingApiController(HotelBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/quote")
    public ResponseEntity<?> quote(@Valid @RequestBody HotelQuoteRequest request) {
        BookingQuote quote = bookingService.quote(
                request.getHotelId(),
                request.getRoomType(),
                request.getCheckIn(),
                request.getCheckOut(),
                request.getRooms(),
                request.getAdults(),
                request.getChildren()
        );
        return ResponseEntity.ok(quote);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody HotelBookingRequest request) {
        HotelBooking booking = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(booking));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable Long id) {
        HotelBooking booking = bookingService.getBooking(id);
        return ResponseEntity.ok(toResponse(booking));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        HotelBooking booking = bookingService.cancelBooking(id);
        return ResponseEntity.ok(toResponse(booking));
    }

    private Map<String, Object> toResponse(HotelBooking booking) {
        return Map.ofEntries(
                Map.entry("id", booking.getId()),
                Map.entry("hotel", Map.ofEntries(
                        Map.entry("id", booking.getHotel().getId()),
                        Map.entry("name", booking.getHotel().getName()),
                        Map.entry("city", booking.getHotel().getCity()),
                        Map.entry("country", booking.getHotel().getCountry())
                )),
                Map.entry("roomType", booking.getRoomType()),
                Map.entry("checkIn", booking.getCheckIn()),
                Map.entry("checkOut", booking.getCheckOut()),
                Map.entry("rooms", booking.getRooms()),
                Map.entry("adults", booking.getAdults()),
                Map.entry("children", booking.getChildren()),
                Map.entry("guestFullName", booking.getGuestFullName()),
                Map.entry("guestEmail", booking.getGuestEmail()),
                Map.entry("guestPhone", booking.getGuestPhone()),
                Map.entry("paymentMethod", booking.getPaymentMethod()),
                Map.entry("cardLast4", booking.getCardLast4()),
                Map.entry("status", booking.getStatus()),
                Map.entry("subtotal", booking.getSubtotal()),
                Map.entry("taxes", booking.getTaxes()),
                Map.entry("fees", booking.getFees()),
                Map.entry("total", booking.getTotal())
        );
    }
}
