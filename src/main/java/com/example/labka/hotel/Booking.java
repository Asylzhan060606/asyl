package com.example.labka.hotel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Booking {
    private int id;
    private int roomId;
    private List<Integer> guestIds = new ArrayList<>();
    private LocalDate checkIn;
    private LocalDate checkOut;

    public Booking() {
    }

    public Booking(int id, int roomId, List<Integer> guestIds, LocalDate checkIn, LocalDate checkOut) {
        this.id = id;
        this.roomId = roomId;
        if (guestIds != null) {
            this.guestIds = new ArrayList<>(guestIds);
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public List<Integer> getGuestIds() {
        return guestIds;
    }

    public void setGuestIds(List<Integer> guestIds) {
        this.guestIds = guestIds == null ? new ArrayList<>() : new ArrayList<>(guestIds);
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
}
