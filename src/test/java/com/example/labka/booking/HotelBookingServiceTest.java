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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelBookingServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelRoomRepository hotelRoomRepository;

    @Mock
    private HotelBookingRepository hotelBookingRepository;

    @Mock
    private EmailService emailService;

    private HotelBookingService hotelBookingService;

    @BeforeEach
    void setUp() {
        hotelBookingService = new HotelBookingService(
                hotelRepository,
                hotelRoomRepository,
                hotelBookingRepository,
                emailService,
                new BigDecimal("0.12"),
                new BigDecimal("0.03")
        );
    }

    @Test
    void createBookingSendsConfirmationEmail() {
        Hotel hotel = new Hotel();
        hotel.setId(1L);
        hotel.setName("Qonaq Hotel");
        hotel.setCity("Almaty");
        hotel.setCountry("Kazakhstan");

        HotelRoom room = new HotelRoom();
        room.setHotel(hotel);
        room.setType(RoomType.STANDARD);
        room.setCapacity(2);
        room.setTotalRooms(10);
        room.setBasePrice(new BigDecimal("100.00"));

        HotelBookingRequest request = new HotelBookingRequest();
        request.setHotelId(1L);
        request.setRoomType(RoomType.STANDARD);
        request.setCheckIn(LocalDate.of(2026, 5, 1));
        request.setCheckOut(LocalDate.of(2026, 5, 3));
        request.setRooms(1);
        request.setAdults(2);
        request.setChildren(0);
        request.setGuestFullName("Asyl User");
        request.setGuestEmail("guest@example.com");
        request.setGuestPhone("77001234567");
        request.setPaymentMethod("Card");
        request.setCardLast4("1234");

        when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));
        when(hotelRoomRepository.findByHotelIdAndType(1L, RoomType.STANDARD)).thenReturn(Optional.of(room));
        when(hotelBookingRepository.countBookedRooms(1L, RoomType.STANDARD, request.getCheckIn(), request.getCheckOut(), BookingStatus.CANCELLED))
                .thenReturn(0);
        when(hotelBookingRepository.save(any(HotelBooking.class))).thenAnswer(invocation -> {
            HotelBooking booking = invocation.getArgument(0);
            booking.setId(10L);
            return booking;
        });

        HotelBooking saved = hotelBookingService.createBooking(request);

        assertEquals(10L, saved.getId());
        verify(emailService).sendHotelBookingConfirmationEmail(saved);
    }
}
