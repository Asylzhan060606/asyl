package com.example.labka.booking;

import com.example.labka.model.RoomType;

import java.math.BigDecimal;

public class HotelOffer {
    private final Long hotelId;
    private final String hotelName;
    private final String city;
    private final String country;
    private final String imageUrl;
    private final RoomType roomType;
    private final int capacityPerRoom;
    private final int availableRooms;
    private final int nights;
    private final BigDecimal basePricePerNight;
    private final BigDecimal subtotal;
    private final BigDecimal taxes;
    private final BigDecimal fees;
    private final BigDecimal total;

    public HotelOffer(Long hotelId, String hotelName, String city, String country, String imageUrl,
                      RoomType roomType, int capacityPerRoom, int availableRooms,
                      int nights, BigDecimal basePricePerNight, BigDecimal subtotal,
                      BigDecimal taxes, BigDecimal fees, BigDecimal total) {
        this.hotelId = hotelId;
        this.hotelName = hotelName;
        this.city = city;
        this.country = country;
        this.imageUrl = imageUrl;
        this.roomType = roomType;
        this.capacityPerRoom = capacityPerRoom;
        this.availableRooms = availableRooms;
        this.nights = nights;
        this.basePricePerNight = basePricePerNight;
        this.subtotal = subtotal;
        this.taxes = taxes;
        this.fees = fees;
        this.total = total;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public int getCapacityPerRoom() {
        return capacityPerRoom;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public int getNights() {
        return nights;
    }

    public BigDecimal getBasePricePerNight() {
        return basePricePerNight;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxes() {
        return taxes;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
