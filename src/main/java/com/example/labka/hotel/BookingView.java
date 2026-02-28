package com.example.labka.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingView {
    private int id;
    private int roomId;
    private String roomNumber;
    private String roomType;
    private String guestNames;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private long days;
    private BigDecimal totalPrice;

    public BookingView(int id, int roomId, String roomNumber, String roomType, String guestNames,
                       LocalDate checkIn, LocalDate checkOut, long days, BigDecimal totalPrice) {
        this.id = id;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.guestNames = guestNames;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.days = days;
        this.totalPrice = totalPrice;
    }

    public int getId() {
        return id;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getGuestNames() {
        return guestNames;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long getDays() {
        return days;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
