package com.example.labka.booking;

import com.example.labka.model.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingQuote {
    private final Long hotelId;
    private final String hotelName;
    private final RoomType roomType;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int nights;
    private final int rooms;
    private final int adults;
    private final int children;
    private final int capacityPerRoom;
    private final int availableRooms;
    private final BigDecimal basePricePerNight;
    private final BigDecimal subtotal;
    private final BigDecimal taxes;
    private final BigDecimal fees;
    private final BigDecimal total;

    public BookingQuote(Long hotelId, String hotelName, RoomType roomType,
                        LocalDate checkIn, LocalDate checkOut, int nights,
                        int rooms, int adults, int children, int capacityPerRoom,
                        int availableRooms, BigDecimal basePricePerNight,
                        BigDecimal subtotal, BigDecimal taxes, BigDecimal fees,
                        BigDecimal total) {
        this.hotelId = hotelId;
        this.hotelName = hotelName;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.rooms = rooms;
        this.adults = adults;
        this.children = children;
        this.capacityPerRoom = capacityPerRoom;
        this.availableRooms = availableRooms;
        this.basePricePerNight = basePricePerNight;
        this.subtotal = subtotal;
        this.taxes = taxes;
        this.fees = fees;
        this.total = total;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public String getHotelName() {
        return hotelName;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getNights() {
        return nights;
    }

    public int getRooms() {
        return rooms;
    }

    public int getAdults() {
        return adults;
    }

    public int getChildren() {
        return children;
    }

    public int getCapacityPerRoom() {
        return capacityPerRoom;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public BigDecimal getBasePricePerNight() {
        return basePricePerNight;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxes() {
        return taxes;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
