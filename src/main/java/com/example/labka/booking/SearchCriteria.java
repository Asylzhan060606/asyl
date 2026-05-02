package com.example.labka.booking;

import java.time.LocalDate;

public class SearchCriteria {
    private final String city;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int rooms;
    private final int adults;
    private final int children;

    public SearchCriteria(String city, LocalDate checkIn, LocalDate checkOut,
                          int rooms, int adults, int children) {
        this.city = city;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.rooms = rooms;
        this.adults = adults;
        this.children = children;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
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
}
