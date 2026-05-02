package com.example.labka.controller;

import com.example.labka.api.dto.HotelBookingRequest;
import com.example.labka.booking.BookingQuote;
import com.example.labka.booking.HotelBookingService;
import com.example.labka.booking.HotelOffer;
import com.example.labka.booking.SearchCriteria;
import com.example.labka.model.HotelBooking;
import com.example.labka.model.RoomType;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class BookingFlowController {
    private final HotelBookingService bookingService;

    public BookingFlowController(HotelBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String city,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                         @RequestParam(defaultValue = "1") int rooms,
                         @RequestParam(defaultValue = "1") int adults,
                         @RequestParam(defaultValue = "0") int children,
                         Model model) {
        SearchCriteria criteria = new SearchCriteria(city, checkIn, checkOut, rooms, adults, children);
        model.addAttribute("criteria", criteria);

        if (checkIn == null || checkOut == null) {
            model.addAttribute("error", "Select check-in and check-out dates.");
            return "search";
        }

        try {
            List<HotelOffer> offers = bookingService.search(city, checkIn, checkOut, adults, children, rooms);
            model.addAttribute("offers", offers);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        return "search";
    }

    @GetMapping("/book")
    public String bookForm(@RequestParam Long hotelId,
                           @RequestParam String roomType,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                           @RequestParam(defaultValue = "1") int rooms,
                           @RequestParam(defaultValue = "1") int adults,
                           @RequestParam(defaultValue = "0") int children,
                           Model model) {
        HotelBookingRequest form = new HotelBookingRequest();
        form.setHotelId(hotelId);
        try {
            form.setRoomType(RoomType.fromText(roomType));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("form", form);
            return "booking";
        }
        form.setCheckIn(checkIn);
        form.setCheckOut(checkOut);
        form.setRooms(rooms);
        form.setAdults(adults);
        form.setChildren(children);
        model.addAttribute("form", form);
        addQuote(model, form);
        return "booking";
    }

    @PostMapping("/book")
    public String bookSubmit(@Valid @ModelAttribute("form") HotelBookingRequest form,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.toList()));
            addQuote(model, form);
            return "booking";
        }

        try {
            HotelBooking booking = bookingService.createBooking(form);
            return "redirect:/booking/confirmation?id=" + booking.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            addQuote(model, form);
            return "booking";
        }
    }

    @GetMapping("/booking/confirmation")
    public String confirmation(@RequestParam Long id, Model model) {
        HotelBooking booking = bookingService.getBooking(id);
        model.addAttribute("booking", booking);
        return "booking_success";
    }

    @PostMapping("/booking/cancel")
    public String cancel(@RequestParam Long id, Model model) {
        HotelBooking booking = bookingService.cancelBooking(id);
        model.addAttribute("booking", booking);
        model.addAttribute("cancelled", true);
        return "booking_success";
    }

    private void addQuote(Model model, HotelBookingRequest form) {
        try {
            BookingQuote quote = bookingService.quote(
                    form.getHotelId(),
                    form.getRoomType(),
                    form.getCheckIn(),
                    form.getCheckOut(),
                    form.getRooms(),
                    form.getAdults(),
                    form.getChildren()
            );
            model.addAttribute("quote", quote);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
    }
}
