package com.example.labka.hotel;

import java.math.BigDecimal;

public final class RoomPolicy {
    public static final String TYPE_STANDARD = "Standard";
    public static final String TYPE_LUXURY = "Luxury";

    public static final int STANDARD_LIMIT = 10;
    public static final int LUXURY_LIMIT = 5;

    private static final BigDecimal STANDARD_PRICE_PER_DAY = new BigDecimal("15000");
    private static final BigDecimal STANDARD_PRICE_PER_HALF_DAY = new BigDecimal("9000");
    private static final BigDecimal STANDARD_PRICE_PER_HOUR = new BigDecimal("2500");

    private static final BigDecimal LUXURY_PRICE_PER_DAY = new BigDecimal("30000");
    private static final BigDecimal LUXURY_PRICE_PER_HALF_DAY = new BigDecimal("18000");
    private static final BigDecimal LUXURY_PRICE_PER_HOUR = new BigDecimal("5000");

    private RoomPolicy() {
    }

    public static String normalizeType(String type) {
        if (type == null) {
            return "";
        }
        if (TYPE_STANDARD.equalsIgnoreCase(type)) {
            return TYPE_STANDARD;
        }
        if (TYPE_LUXURY.equalsIgnoreCase(type)) {
            return TYPE_LUXURY;
        }
        return "";
    }

    public static boolean isSupportedType(String type) {
        return !normalizeType(type).isEmpty();
    }

    public static int getLimitForType(String type) {
        String normalized = normalizeType(type);
        if (TYPE_STANDARD.equals(normalized)) {
            return STANDARD_LIMIT;
        }
        if (TYPE_LUXURY.equals(normalized)) {
            return LUXURY_LIMIT;
        }
        return 0;
    }

    public static void applyPrices(Room room) {
        if (room == null) {
            return;
        }
        String normalized = normalizeType(room.getType());
        room.setType(normalized);
        if (TYPE_STANDARD.equals(normalized)) {
            room.setPricePerDay(STANDARD_PRICE_PER_DAY);
            room.setPricePerHalfDay(STANDARD_PRICE_PER_HALF_DAY);
            room.setPricePerHour(STANDARD_PRICE_PER_HOUR);
            return;
        }
        if (TYPE_LUXURY.equals(normalized)) {
            room.setPricePerDay(LUXURY_PRICE_PER_DAY);
            room.setPricePerHalfDay(LUXURY_PRICE_PER_HALF_DAY);
            room.setPricePerHour(LUXURY_PRICE_PER_HOUR);
        }
    }
}
