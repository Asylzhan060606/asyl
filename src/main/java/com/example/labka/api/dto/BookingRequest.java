package com.example.labka.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class BookingRequest {
    @NotNull
    @Min(1)
    private Integer roomId;
    @NotEmpty
    private List<Integer> guestIds;
    @NotNull
    private LocalDate checkIn;
    @NotNull
    @Min(1)
    private Integer paidAmount;

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public List<Integer> getGuestIds() {
        return guestIds;
    }

    public void setGuestIds(List<Integer> guestIds) {
        this.guestIds = guestIds;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public Integer getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(Integer paidAmount) {
        this.paidAmount = paidAmount;
    }
}
