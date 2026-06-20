package com.bookmystay.models;

import java.util.Arrays;
import java.util.List;

public enum RoomType {
    SINGLE("Single", 100.0, Arrays.asList("Wi-Fi", "TV", "Single Bed")),
    DOUBLE("Double", 150.0, Arrays.asList("Wi-Fi", "TV", "AC", "Double Bed")),
    SUITE("Suite", 250.0, Arrays.asList("Wi-Fi", "TV", "AC", "Minibar", "Jacuzzi", "King Bed"));

    private final String displayName;
    private final double defaultPrice;
    private final List<String> amenities;

    RoomType(String displayName, double defaultPrice, List<String> amenities) {
        this.displayName = displayName;
        this.defaultPrice = defaultPrice;
        this.amenities = amenities;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDefaultPrice() {
        return defaultPrice;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public static RoomType fromString(String text) {
        for (RoomType b : RoomType.values()) {
            if (b.displayName.equalsIgnoreCase(text) || b.name().equalsIgnoreCase(text)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unknown room type: " + text);
    }
}
