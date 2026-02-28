package com.example.labka.hotel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class InMemoryStore {
    private static final InMemoryStore INSTANCE = new InMemoryStore();

    private final List<Room> rooms = new ArrayList<>();
    private final List<Guest> guests = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final AtomicInteger roomId = new AtomicInteger(1);
    private final AtomicInteger guestId = new AtomicInteger(1);
    private final AtomicInteger bookingId = new AtomicInteger(1);

    private InMemoryStore() {
    }

    public static InMemoryStore getInstance() {
        return INSTANCE;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Guest> getGuests() {
        return guests;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public int nextRoomId() {
        return roomId.getAndIncrement();
    }

    public int nextGuestId() {
        return guestId.getAndIncrement();
    }

    public int nextBookingId() {
        return bookingId.getAndIncrement();
    }
}
