package com.example.labka.config;

import com.example.labka.model.Hotel;
import com.example.labka.model.HotelRoom;
import com.example.labka.model.RoomType;
import com.example.labka.repository.HotelRepository;
import com.example.labka.repository.HotelRoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class HotelDataInitializer {
    @Bean
    public CommandLineRunner hotelSeeder(HotelRepository hotelRepository, HotelRoomRepository hotelRoomRepository) {
        return args -> {
            Map<String, String> hotelImages = hotelImages();

            if (hotelRepository.count() == 0) {
                List<Hotel> hotels = List.of(
                    build("The Ritz Paris", "Paris", "France", hotelImages.get("The Ritz Paris")),
                    build("Four Seasons Istanbul", "Istanbul", "Turkey", hotelImages.get("Four Seasons Istanbul")),
                    build("Marina Bay Sands", "Singapore", "Singapore", hotelImages.get("Marina Bay Sands")),
                    build("Burj Al Arab", "Dubai", "United Arab Emirates", hotelImages.get("Burj Al Arab")),
                    build("The Plaza", "New York", "United States", hotelImages.get("The Plaza")),
                    build("The Savoy", "London", "United Kingdom", hotelImages.get("The Savoy")),
                    build("Aman Tokyo", "Tokyo", "Japan", hotelImages.get("Aman Tokyo")),
                    build("Hotel de Russie", "Rome", "Italy", hotelImages.get("Hotel de Russie")),
                    build("The Peninsula Beijing", "Beijing", "China", hotelImages.get("The Peninsula Beijing")),
                    build("Mandarin Oriental Bangkok", "Bangkok", "Thailand", hotelImages.get("Mandarin Oriental Bangkok")),
                    build("Belmond Copacabana Palace", "Rio de Janeiro", "Brazil", hotelImages.get("Belmond Copacabana Palace")),
                    build("Clarion Hotel Sign", "Stockholm", "Sweden", hotelImages.get("Clarion Hotel Sign"))
                );
                hotelRepository.saveAll(hotels);
            } else {
                List<Hotel> existingHotels = hotelRepository.findAll();
                boolean changed = false;
                for (Hotel hotel : existingHotels) {
                    String imageUrl = hotelImages.get(hotel.getName());
                    if (imageUrl != null && !imageUrl.equals(hotel.getImageUrl())) {
                        hotel.setImageUrl(imageUrl);
                        changed = true;
                    }
                }
                if (changed) {
                    hotelRepository.saveAll(existingHotels);
                }
            }

            if (hotelRoomRepository.count() > 0) {
                return;
            }

            List<HotelRoom> rooms = new ArrayList<>();
            for (Hotel hotel : hotelRepository.findAll()) {
                rooms.add(buildRoom(hotel, RoomType.STANDARD, 2, 18, new BigDecimal("120.00"),
                        "Comfortable room with city view."));
                rooms.add(buildRoom(hotel, RoomType.DELUXE, 3, 10, new BigDecimal("180.00"),
                        "Spacious room with premium amenities."));
                rooms.add(buildRoom(hotel, RoomType.SUITE, 4, 6, new BigDecimal("260.00"),
                        "Suite with living area and upgraded services."));
            }
            hotelRoomRepository.saveAll(rooms);
        };
    }

    private static Hotel build(String name, String city, String country, String imageUrl) {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setCountry(country);
        hotel.setImageUrl(imageUrl);
        return hotel;
    }

    private static HotelRoom buildRoom(Hotel hotel, RoomType type, int capacity, int totalRooms,
                                       BigDecimal basePrice, String description) {
        HotelRoom room = new HotelRoom();
        room.setHotel(hotel);
        room.setType(type);
        room.setCapacity(capacity);
        room.setTotalRooms(totalRooms);
        room.setBasePrice(basePrice);
        room.setDescription(description);
        return room;
    }

    private static Map<String, String> hotelImages() {
        Map<String, String> images = new LinkedHashMap<>();
        images.put("The Ritz Paris", "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80");
        images.put("Four Seasons Istanbul", "https://images.unsplash.com/photo-1524231757912-21f4fe3a7200?auto=format&fit=crop&w=1200&q=80");
        images.put("Marina Bay Sands", "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c7/Marina_Bay_Sands_%28I%29.jpg/3840px-Marina_Bay_Sands_%28I%29.jpg");
        images.put("Burj Al Arab", "https://upload.wikimedia.org/wikipedia/en/2/2a/Burj_Al_Arab%2C_Dubai%2C_by_Joi_Ito_Dec2007.jpg");
        images.put("The Plaza", "https://images.unsplash.com/photo-1445019980597-93fa8acb246c?auto=format&fit=crop&w=1200&q=80");
        images.put("The Savoy", "https://upload.wikimedia.org/wikipedia/commons/b/b1/H%C3%B4tel_Savoy_The_Strand_Londres_-_edited.jpg");
        images.put("Aman Tokyo", "https://images.unsplash.com/photo-1496412705862-e0088f16f791?auto=format&fit=crop&w=1200&q=80");
        images.put("Hotel de Russie", "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80");
        images.put("The Peninsula Beijing", "https://upload.wikimedia.org/wikipedia/commons/f/f5/The_Peninsula_Beijing_in_2017.jpg");
        images.put("Mandarin Oriental Bangkok", "https://upload.wikimedia.org/wikipedia/commons/e/e5/Mandarin_Oriental_Bangkok_Bang_Rak.jpg");
        images.put("Belmond Copacabana Palace", "https://upload.wikimedia.org/wikipedia/commons/5/54/Hotel_Copacabana_Palace%2C_R%C3%ADo_de_Janeiro_A74224720241122.jpg");
        images.put("Clarion Hotel Sign", "https://images.unsplash.com/photo-1500916434205-0c77489c6cf7?auto=format&fit=crop&w=1200&q=80");
        return images;
    }
}
