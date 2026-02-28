package com.example.labka.hotel;

import java.util.ArrayList;
import java.util.List;

public class GuestDao {
    private final InMemoryStore store = InMemoryStore.getInstance();

    public List<Guest> findAll() {
        return new ArrayList<>(store.getGuests());
    }

    public Guest findById(int id) {
        for (Guest guest : store.getGuests()) {
            if (guest.getId() == id) {
                return guest;
            }
        }
        return null;
    }

    public void create(Guest guest) {
        guest.setId(store.nextGuestId());
        store.getGuests().add(guest);
    }

    public void update(Guest guest) {
        Guest existing = findById(guest.getId());
        if (existing != null) {
            existing.setFullName(guest.getFullName());
            existing.setPhone(guest.getPhone());
            existing.setEmail(guest.getEmail());
            existing.setPassportNumber(guest.getPassportNumber());
            existing.setNationalId(guest.getNationalId());
            existing.setAddress(guest.getAddress());
        }
    }

    public void delete(int id) {
        store.getGuests().removeIf(guest -> guest.getId() == id);
        store.getBookings().removeIf(booking -> booking.getGuestIds().contains(id));
    }
}
