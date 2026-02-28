package com.example.labka.hotel;

import java.util.ArrayList;
import java.util.List;

public class RoomDao {
    private final InMemoryStore store = InMemoryStore.getInstance();

    public List<Room> findAll() {
        return new ArrayList<>(store.getRooms());
    }

    public Room findById(int id) {
        for (Room room : store.getRooms()) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }

    public void create(Room room) {
        room.setId(store.nextRoomId());
        store.getRooms().add(room);
    }

    public void update(Room room) {
        Room existing = findById(room.getId());
        if (existing != null) {
            existing.setNumber(room.getNumber());
            existing.setType(room.getType());
            existing.setPricePerDay(room.getPricePerDay());
            existing.setPricePerHalfDay(room.getPricePerHalfDay());
            existing.setPricePerHour(room.getPricePerHour());
            existing.setCapacity(room.getCapacity());
        }
    }

    public int countByType(String type, int ignoreId) {
        String normalizedType = RoomPolicy.normalizeType(type);
        int count = 0;
        for (Room room : store.getRooms()) {
            if (room.getId() == ignoreId) {
                continue;
            }
            if (normalizedType.equalsIgnoreCase(room.getType())) {
                count++;
            }
        }
        return count;
    }

    public int countByType(String type) {
        return countByType(type, -1);
    }

    public void delete(int id) {
        store.getRooms().removeIf(room -> room.getId() == id);
        store.getBookings().removeIf(booking -> booking.getRoomId() == id);
    }
}
