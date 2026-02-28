package com.example.labka.hotel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class BookingDao {
    private final InMemoryStore store = InMemoryStore.getInstance();

    public List<BookingView> findAll() {
        List<BookingView> bookings = new ArrayList<>();
        for (Booking booking : store.getBookings()) {
            Room room = findRoom(booking.getRoomId());
            String roomNumber = room == null ? "No data" : room.getNumber();
            String roomType = room == null ? "-" : room.getType();
            String guestNames = resolveGuestNames(booking.getGuestIds());

            long days = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
            BigDecimal totalPrice = BigDecimal.ZERO;
            if (room != null && room.getPricePerDay() != null && days > 0) {
                totalPrice = room.getPricePerDay().multiply(BigDecimal.valueOf(days));
            }

            bookings.add(new BookingView(
                    booking.getId(),
                    booking.getRoomId(),
                    roomNumber,
                    roomType,
                    guestNames,
                    booking.getCheckIn(),
                    booking.getCheckOut(),
                    days,
                    totalPrice
            ));
        }
        return bookings;
    }

    public Booking findById(int id) {
        for (Booking booking : store.getBookings()) {
            if (booking.getId() == id) {
                return booking;
            }
        }
        return null;
    }

    public void create(Booking booking) {
        booking.setId(store.nextBookingId());
        store.getBookings().add(booking);
    }

    public void update(Booking booking) {
        Booking existing = findById(booking.getId());
        if (existing != null) {
            existing.setRoomId(booking.getRoomId());
            existing.setGuestIds(booking.getGuestIds());
            existing.setCheckIn(booking.getCheckIn());
            existing.setCheckOut(booking.getCheckOut());
        }
    }

    public void delete(int id) {
        store.getBookings().removeIf(booking -> booking.getId() == id);
    }

    private Room findRoom(int id) {
        for (Room room : store.getRooms()) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }

    public boolean hasConflict(Booking booking, int ignoreId) {
        for (Booking existing : store.getBookings()) {
            if (existing.getId() == ignoreId) {
                continue;
            }
            if (existing.getRoomId() != booking.getRoomId()) {
                continue;
            }
            if (datesOverlap(existing.getCheckIn(), existing.getCheckOut(),
                    booking.getCheckIn(), booking.getCheckOut())) {
                return true;
            }
        }
        return false;
    }

    public Map<String, Integer> countBookedRoomsByType(LocalDate date) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put(RoomPolicy.TYPE_STANDARD, 0);
        counts.put(RoomPolicy.TYPE_LUXURY, 0);

        for (Booking booking : store.getBookings()) {
            if (date != null && !isDateInsideRange(date, booking.getCheckIn(), booking.getCheckOut())) {
                continue;
            }
            Room room = findRoom(booking.getRoomId());
            if (room == null) {
                continue;
            }
            String type = RoomPolicy.normalizeType(room.getType());
            if (counts.containsKey(type)) {
                counts.put(type, counts.get(type) + 1);
            }
        }
        return counts;
    }

    private boolean datesOverlap(LocalDate startA, LocalDate endA,
                                 LocalDate startB, LocalDate endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    private boolean isDateInsideRange(LocalDate date, LocalDate checkIn, LocalDate checkOut) {
        return (date.isEqual(checkIn) || date.isAfter(checkIn)) && date.isBefore(checkOut);
    }

    private String resolveGuestNames(List<Integer> guestIds) {
        if (guestIds == null || guestIds.isEmpty()) {
            return "No data";
        }
        Set<Integer> unique = new HashSet<>(guestIds);
        String names = store.getGuests().stream()
                .filter(guest -> unique.contains(guest.getId()))
                .map(Guest::getFullName)
                .collect(Collectors.joining(", "));
        return names.isEmpty() ? "No data" : names;
    }
}
