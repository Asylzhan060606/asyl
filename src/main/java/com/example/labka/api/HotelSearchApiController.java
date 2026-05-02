package com.example.labka.api;

import com.example.labka.booking.HotelBookingService;
import com.example.labka.booking.HotelOffer;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelSearchApiController {
    private final HotelBookingService bookingService;

    public HotelSearchApiController(HotelBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam(required = false) String city,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                                    @RequestParam(defaultValue = "1") int rooms,
                                    @RequestParam(defaultValue = "1") int adults,
                                    @RequestParam(defaultValue = "0") int children) {
        List<HotelOffer> offers = bookingService.search(city, checkIn, checkOut, adults, children, rooms);
        return ResponseEntity.ok(offers);
    }
}
