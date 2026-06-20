package com.bookmystay.services;

import com.bookmystay.models.RoomType;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.Map;

public class InventoryService {
    // Room type (e.g., "Single") -> Available Count
    private final Map<String, Integer> roomInventory = new HashMap<>();
    
    // Room type (e.g., "Single") -> Price per night
    private final Map<String, Double> roomPrices = new HashMap<>();

    public InventoryService() {
        // Initialize default inventory and pricing from RoomType enum
        for (RoomType type : RoomType.values()) {
            initializeRoom(type.getDisplayName(), 0, type.getDefaultPrice());
        }
    }

    public void initializeRoom(String typeName, int count, double price) {
        roomInventory.put(typeName, count);
        roomPrices.put(typeName, price);
    }

    public void updateRoomCount(String typeName, int count) {
        if (!roomInventory.containsKey(typeName)) {
            throw new IllegalArgumentException("Room type does not exist: " + typeName);
        }
        if (count < 0) {
            throw new IllegalArgumentException("Room count cannot be negative");
        }
        roomInventory.put(typeName, count);
    }

    public void updateRoomPrice(String typeName, double price) {
        if (!roomPrices.containsKey(typeName)) {
            throw new IllegalArgumentException("Room type does not exist: " + typeName);
        }
        if (price < 0.0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        roomPrices.put(typeName, price);
    }

    public int getAvailableCount(String typeName) {
        return roomInventory.getOrDefault(typeName, 0);
    }

    public double getRoomPrice(String typeName) {
        return roomPrices.getOrDefault(typeName, 0.0);
    }

    public boolean hasRoomType(String typeName) {
        return roomInventory.containsKey(typeName);
    }

    public Map<String, Integer> getInventory() {
        return new HashMap<>(roomInventory);
    }

    public Map<String, Double> getPrices() {
        return new HashMap<>(roomPrices);
    }

    // --- Use Case 2 Extensions ---

    /**
     * Get list of room amenities.
     */
    public List<String> getAmenities(String typeName) {
        try {
            return RoomType.fromString(typeName).getAmenities();
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Get map of available room types (count > 0).
     */
    public Map<String, Integer> getAvailableRooms() {
        Map<String, Integer> available = new HashMap<>();
        for (Map.Entry<String, Integer> entry : roomInventory.entrySet()) {
            if (entry.getValue() > 0) {
                available.put(entry.getKey(), entry.getValue());
            }
        }
        return available;
    }

    /**
     * Check if a room type is available.
     */
    public boolean isRoomAvailable(String typeName) {
        return getAvailableCount(typeName) > 0;
    }
}

