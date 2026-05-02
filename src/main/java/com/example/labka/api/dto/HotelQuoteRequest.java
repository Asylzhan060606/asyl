package com.example.labka.api.dto;

import com.example.labka.model.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class HotelQuoteRequest {
    @NotNull(message = "Hotel is required.")
    private Long hotelId;

    @NotNull(message = "Room type is required.")
    private RoomType roomType;

    @NotNull(message = "Check-in date is required.")
    private LocalDate checkIn;

    @NotNull(message = "Check-out date is required.")
    private LocalDate checkOut;

    @Min(value = 1, message = "Rooms must be at least 1.")
    private int rooms;

    @Min(value = 1, message = "Adults must be at least 1.")
    private int adults;

    @Min(value = 0, message = "Children cannot be negative.")
    private int children;

    public Long getHotelId() {
        return hotelId;
    }

    public void setHotelId(Long hotelId) {
        this.hotelId = hotelId;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public int getRooms() {
        return rooms;
    }

    public void setRooms(int rooms) {
        this.rooms = rooms;
    }

    public int getAdults() {
        return adults;
    }

    public void setAdults(int adults) {
        this.adults = adults;
    }

    public int getChildren() {
        return children;
    }

    public void setChildren(int children) {
        this.children = children;
    }
}
