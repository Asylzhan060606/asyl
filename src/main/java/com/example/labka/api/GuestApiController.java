package com.example.labka.api;

import com.example.labka.api.dto.GuestRequest;
import com.example.labka.hotel.Guest;
import com.example.labka.hotel.GuestDao;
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

import java.util.Map;

@RestController
@RequestMapping("/api/guests")
public class GuestApiController {
    private final GuestDao guestDao = new GuestDao();

    @GetMapping
    public ResponseEntity<?> all() {
        return ResponseEntity.ok(guestDao.findAll());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody GuestRequest request) {
        Guest guest = mapRequest(new Guest(), request);
        guestDao.create(guest);
        return ResponseEntity.status(HttpStatus.CREATED).body(guest);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody GuestRequest request) {
        Guest existing = guestDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Guest not found."));
        }
        Guest guest = mapRequest(new Guest(), request);
        guest.setId(id);
        guestDao.update(guest);
        return ResponseEntity.ok(guestDao.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        Guest existing = guestDao.findById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Guest not found."));
        }
        guestDao.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Guest mapRequest(Guest guest, GuestRequest request) {
        guest.setFullName(request.getFullName());
        guest.setPhone(request.getPhone());
        guest.setEmail(request.getEmail());
        guest.setPassportNumber(request.getPassportNumber());
        guest.setNationalId(request.getNationalId());
        guest.setAddress(request.getAddress());
        return guest;
    }
}
