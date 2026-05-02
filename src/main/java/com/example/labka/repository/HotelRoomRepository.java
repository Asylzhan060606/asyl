package com.example.labka.repository;

import com.example.labka.model.HotelRoom;
import com.example.labka.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HotelRoomRepository extends JpaRepository<HotelRoom, Long> {
    List<HotelRoom> findByHotelId(Long hotelId);

    Optional<HotelRoom> findByHotelIdAndType(Long hotelId, RoomType type);
}
