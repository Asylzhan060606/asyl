package com.example.labka.repository;

import com.example.labka.model.BookingStatus;
import com.example.labka.model.HotelBooking;
import com.example.labka.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface HotelBookingRepository extends JpaRepository<HotelBooking, Long> {
    @Query("""
            select coalesce(sum(b.rooms), 0)
            from HotelBooking b
            where b.hotel.id = :hotelId
              and b.roomType = :roomType
              and b.status <> :cancelled
              and b.checkIn < :checkOut
              and b.checkOut > :checkIn
            """)
    int countBookedRooms(@Param("hotelId") Long hotelId,
                         @Param("roomType") RoomType roomType,
                         @Param("checkIn") LocalDate checkIn,
                         @Param("checkOut") LocalDate checkOut,
                         @Param("cancelled") BookingStatus cancelled);
}
