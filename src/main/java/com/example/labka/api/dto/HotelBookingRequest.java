package com.example.labka.api.dto;

import com.example.labka.model.RoomType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class HotelBookingRequest {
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

    @NotBlank(message = "Full name is required.")
    @Size(max = 120, message = "Name must be at most 120 characters.")
    private String guestFullName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Email is invalid.")
    private String guestEmail;

    @NotBlank(message = "Phone is required.")
    @Size(max = 40, message = "Phone must be at most 40 characters.")
    private String guestPhone;

    @NotBlank(message = "Payment method is required.")
    private String paymentMethod;

    @Size(max = 4, message = "Card last 4 must be 4 digits.")
    private String cardLast4;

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

    public String getGuestFullName() {
        return guestFullName;
    }

    public void setGuestFullName(String guestFullName) {
        this.guestFullName = guestFullName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCardLast4() {
        return cardLast4;
    }

    public void setCardLast4(String cardLast4) {
        this.cardLast4 = cardLast4;
    }
}
