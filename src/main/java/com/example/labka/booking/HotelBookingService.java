package com.example.labka.booking;

import com.example.labka.api.dto.HotelBookingRequest;
import com.example.labka.model.BookingStatus;
import com.example.labka.model.Hotel;
import com.example.labka.model.HotelBooking;
import com.example.labka.model.HotelRoom;
import com.example.labka.model.RoomType;
import com.example.labka.repository.HotelBookingRepository;
import com.example.labka.repository.HotelRepository;
import com.example.labka.repository.HotelRoomRepository;
import com.example.labka.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class HotelBookingService {
    private final HotelRepository hotelRepository;
    private final HotelRoomRepository hotelRoomRepository;
    private final HotelBookingRepository hotelBookingRepository;
    private final EmailService emailService;
    private final BigDecimal taxRate;
    private final BigDecimal serviceFeeRate;

    public HotelBookingService(HotelRepository hotelRepository,
                               HotelRoomRepository hotelRoomRepository,
                               HotelBookingRepository hotelBookingRepository,
                               EmailService emailService,
                               @Value("${booking.tax-rate:0.12}") BigDecimal taxRate,
                               @Value("${booking.service-fee-rate:0.03}") BigDecimal serviceFeeRate) {
        this.hotelRepository = hotelRepository;
        this.hotelRoomRepository = hotelRoomRepository;
        this.hotelBookingRepository = hotelBookingRepository;
        this.emailService = emailService;
        this.taxRate = taxRate;
        this.serviceFeeRate = serviceFeeRate;
    }

    public List<HotelOffer> search(String city, LocalDate checkIn, LocalDate checkOut,
                                   int adults, int children, int roomsRequested) {
        validateDates(checkIn, checkOut);
        validateGuestCounts(adults, children, roomsRequested);

        List<Hotel> hotels = (city == null || city.isBlank())
                ? hotelRepository.findAll()
                : hotelRepository.findByCityIgnoreCaseContaining(city.trim());

        int totalGuests = adults + children;
        int nights = Math.toIntExact(ChronoUnit.DAYS.between(checkIn, checkOut));
        List<HotelOffer> offers = new ArrayList<>();

        for (Hotel hotel : hotels) {
            List<HotelRoom> rooms = hotelRoomRepository.findByHotelId(hotel.getId());
            for (HotelRoom room : rooms) {
                int availableRooms = availableRooms(hotel.getId(), room.getType(), checkIn, checkOut);
                if (availableRooms < roomsRequested) {
                    continue;
                }
                if (totalGuests > room.getCapacity() * roomsRequested) {
                    continue;
                }
                PriceBreakdown breakdown = calculate(room.getBasePrice(), nights, roomsRequested);
                offers.add(new HotelOffer(
                        hotel.getId(),
                        hotel.getName(),
                        hotel.getCity(),
                        hotel.getCountry(),
                        hotel.getImageUrl(),
                        room.getType(),
                        room.getCapacity(),
                        availableRooms,
                        nights,
                        breakdown.basePricePerNight(),
                        breakdown.subtotal(),
                        breakdown.taxes(),
                        breakdown.fees(),
                        breakdown.total()
                ));
            }
        }
        return offers;
    }

    public BookingQuote quote(Long hotelId, RoomType roomType, LocalDate checkIn, LocalDate checkOut,
                              int roomsRequested, int adults, int children) {
        validateDates(checkIn, checkOut);
        validateGuestCounts(adults, children, roomsRequested);

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found."));
        HotelRoom room = hotelRoomRepository.findByHotelIdAndType(hotelId, roomType)
                .orElseThrow(() -> new IllegalArgumentException("Room type is not available."));

        int availableRooms = availableRooms(hotelId, roomType, checkIn, checkOut);
        if (availableRooms < roomsRequested) {
            throw new IllegalArgumentException("Not enough rooms available for selected dates.");
        }

        int totalGuests = adults + children;
        if (totalGuests > room.getCapacity() * roomsRequested) {
            throw new IllegalArgumentException("Selected rooms cannot accommodate all guests.");
        }

        int nights = Math.toIntExact(ChronoUnit.DAYS.between(checkIn, checkOut));
        PriceBreakdown breakdown = calculate(room.getBasePrice(), nights, roomsRequested);

        return new BookingQuote(
                hotel.getId(),
                hotel.getName(),
                roomType,
                checkIn,
                checkOut,
                nights,
                roomsRequested,
                adults,
                children,
                room.getCapacity(),
                availableRooms,
                breakdown.basePricePerNight(),
                breakdown.subtotal(),
                breakdown.taxes(),
                breakdown.fees(),
                breakdown.total()
        );
    }

    public HotelBooking createBooking(HotelBookingRequest request) {
        RoomType roomType = request.getRoomType();
        validatePayment(request.getPaymentMethod(), request.getCardLast4());
        BookingQuote quote = quote(
                request.getHotelId(),
                roomType,
                request.getCheckIn(),
                request.getCheckOut(),
                request.getRooms(),
                request.getAdults(),
                request.getChildren()
        );

        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found."));

        HotelBooking booking = new HotelBooking();
        booking.setHotel(hotel);
        booking.setRoomType(roomType);
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setRooms(request.getRooms());
        booking.setAdults(request.getAdults());
        booking.setChildren(request.getChildren());
        booking.setGuestFullName(request.getGuestFullName());
        booking.setGuestEmail(request.getGuestEmail());
        booking.setGuestPhone(request.getGuestPhone());
        booking.setPaymentMethod(request.getPaymentMethod());
        booking.setCardLast4(normalizeLast4(request.getCardLast4()));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setSubtotal(quote.getSubtotal());
        booking.setTaxes(quote.getTaxes());
        booking.setFees(quote.getFees());
        booking.setTotal(quote.getTotal());

        HotelBooking savedBooking = hotelBookingRepository.save(booking);
        emailService.sendHotelBookingConfirmationEmail(savedBooking);
        return savedBooking;
    }

    public HotelBooking getBooking(Long id) {
        return hotelBookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));
    }

    public HotelBooking cancelBooking(Long id) {
        HotelBooking booking = getBooking(id);
        booking.setStatus(BookingStatus.CANCELLED);
        return hotelBookingRepository.save(booking);
    }

    private int availableRooms(Long hotelId, RoomType roomType, LocalDate checkIn, LocalDate checkOut) {
        HotelRoom room = hotelRoomRepository.findByHotelIdAndType(hotelId, roomType)
                .orElseThrow(() -> new IllegalArgumentException("Room type is not available."));
        int booked = hotelBookingRepository.countBookedRooms(
                hotelId, roomType, checkIn, checkOut, BookingStatus.CANCELLED);
        return Math.max(room.getTotalRooms() - booked, 0);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
    }

    private void validateGuestCounts(int adults, int children, int rooms) {
        if (rooms <= 0) {
            throw new IllegalArgumentException("Select at least 1 room.");
        }
        if (adults <= 0) {
            throw new IllegalArgumentException("Select at least 1 adult.");
        }
        if (children < 0) {
            throw new IllegalArgumentException("Children count cannot be negative.");
        }
    }

    private void validatePayment(String paymentMethod, String cardLast4) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method is required.");
        }
        if ("Card".equalsIgnoreCase(paymentMethod)) {
            String normalized = normalizeLast4(cardLast4);
            if (normalized == null || normalized.length() != 4) {
                throw new IllegalArgumentException("Provide the last 4 digits for card payments.");
            }
        }
    }

    private PriceBreakdown calculate(BigDecimal basePricePerNight, int nights, int rooms) {
        BigDecimal nightCount = BigDecimal.valueOf(nights);
        BigDecimal roomCount = BigDecimal.valueOf(rooms);
        BigDecimal subtotal = basePricePerNight.multiply(nightCount).multiply(roomCount);
        BigDecimal taxes = subtotal.multiply(taxRate);
        BigDecimal fees = subtotal.multiply(serviceFeeRate);
        return new PriceBreakdown(
                basePricePerNight,
                money(subtotal),
                money(taxes),
                money(fees),
                money(subtotal.add(taxes).add(fees))
        );
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeLast4(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record PriceBreakdown(BigDecimal basePricePerNight, BigDecimal subtotal,
                                  BigDecimal taxes, BigDecimal fees, BigDecimal total) {
    }
}
