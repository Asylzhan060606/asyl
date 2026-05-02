package com.example.labka.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class HotelRequest {
    @NotBlank(message = "Name is required.")
    @Size(max = 120, message = "Name must be at most 120 characters.")
    private String name;

    @NotBlank(message = "City is required.")
    @Size(max = 80, message = "City must be at most 80 characters.")
    private String city;

    @NotBlank(message = "Country is required.")
    @Size(max = 80, message = "Country must be at most 80 characters.")
    private String country;

    @Size(max = 255, message = "Image URL must be at most 255 characters.")
    private String imageUrl;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
