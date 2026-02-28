package com.example.labka.hotel;

import java.math.BigDecimal;

public class Room {
    private int id;
    private String number;
    private String type;
    private BigDecimal pricePerDay;
    private BigDecimal pricePerHalfDay;
    private BigDecimal pricePerHour;
    private int capacity;

    public Room() {
    }

    public Room(int id, String number, String type, BigDecimal pricePerDay,
                BigDecimal pricePerHalfDay, BigDecimal pricePerHour, int capacity) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.pricePerHalfDay = pricePerHalfDay;
        this.pricePerHour = pricePerHour;
        this.capacity = capacity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public BigDecimal getPricePerHalfDay() {
        return pricePerHalfDay;
    }

    public void setPricePerHalfDay(BigDecimal pricePerHalfDay) {
        this.pricePerHalfDay = pricePerHalfDay;
    }

    public BigDecimal getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(BigDecimal pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
