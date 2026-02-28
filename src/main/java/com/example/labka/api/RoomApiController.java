package com.example.labka.api;

import com.example.labka.api.dto.RoomRequest;
import com.example.labka.hotel.BookingDao;
import com.example.labka.hotel.Room;
import com.example.labka.hotel.RoomDao;
import com.example.labka.hotel.RoomPolicy;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomApiController {
    private final RoomDao roomDao = new RoomDao();
    private final BookingDao bookingDao = new BookingDao();

    @GetMapping
    public ResponseEntity<?> all() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("rooms", roomDao.findAll());
        payload.put("availability", availability());
        return ResponseEntity.ok(payload);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody RoomRequest request) {
        Room room = mapRequest(new Room(), request);
        String error = validateRoom(room, 0);
        if (error != null) {
            return badRequest(error);
        }
        RoomPolicy.applyPrices(room);
        roomDao.create(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(room);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody RoomRequest request) {
        Room existing = roomDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Room not found."));
        }
        Room room = mapRequest(new Room(), request);
        room.setId(id);
        String error = validateRoom(room, id);
        if (error != null) {
            return badRequest(error);
        }
        RoomPolicy.applyPrices(room);
        roomDao.update(room);
        return ResponseEntity.ok(roomDao.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        Room existing = roomDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Room not found."));
        }
        roomDao.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Room mapRequest(Room room, RoomRequest request) {
        room.setNumber(request.getNumber());
        room.setType(request.getType());
        room.setCapacity(request.getCapacity());
        return room;
    }

    private String validateRoom(Room room, int ignoreId) {
        if (!RoomPolicy.isSupportedType(room.getType())) {
            return "Only Standard and Luxury room types are allowed.";
        }
        String normalizedType = RoomPolicy.normalizeType(room.getType());
        int limit = RoomPolicy.getLimitForType(normalizedType);
        int currentCount = roomDao.countByType(normalizedType, ignoreId);
        if (currentCount >= limit) {
            return normalizedType + " room limit reached. Max: " + limit + ".";
        }
        room.setType(normalizedType);
        return null;
    }

    private Map<String, Integer> availability() {
        int standardTotal = roomDao.countByType(RoomPolicy.TYPE_STANDARD);
        int luxuryTotal = roomDao.countByType(RoomPolicy.TYPE_LUXURY);
        Map<String, Integer> booked = bookingDao.countBookedRoomsByType(null);
        int standardBooked = booked.getOrDefault(RoomPolicy.TYPE_STANDARD, 0);
        int luxuryBooked = booked.getOrDefault(RoomPolicy.TYPE_LUXURY, 0);

        return Map.of(
                "standardTotal", standardTotal,
                "luxuryTotal", luxuryTotal,
                "standardBooked", standardBooked,
                "luxuryBooked", luxuryBooked,
                "standardAvailable", Math.max(standardTotal - standardBooked, 0),
                "luxuryAvailable", Math.max(luxuryTotal - luxuryBooked, 0)
        );
    }

    private ResponseEntity<Map<String, String>> badRequest(String error) {
        return ResponseEntity.badRequest().body(Map.of("error", error));
    }
}
