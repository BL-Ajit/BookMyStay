package com.bookmystay.services;

import com.bookmystay.models.RoomType;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public class InventoryService {
    // Room type (e.g., "Single") -> Available Count
    private final Map<String, Integer> roomInventory = new HashMap<>();
    
    // Room type (e.g., "Single") -> Price per night
    private final Map<String, Double> roomPrices = new HashMap<>();

    // Room type (e.g., "Single") -> Set of physical Room IDs (e.g., "101", "102")
    private final Map<String, Set<String>> roomTypeToRooms = new HashMap<>();

    public InventoryService() {
        // Setup default physical rooms
        initializePhysicalRooms();

        // Initialize default inventory and pricing from RoomType enum
        for (RoomType type : RoomType.values()) {
            String typeName = type.getDisplayName();
            // Set count to match number of physical rooms initialized
            int count = roomTypeToRooms.getOrDefault(typeName, Collections.emptySet()).size();
            initializeRoom(typeName, count, type.getDefaultPrice());
        }
    }

    private void initializePhysicalRooms() {
        Set<String> singleRooms = new HashSet<>();
        singleRooms.add("101");
        singleRooms.add("102");
        singleRooms.add("103");
        singleRooms.add("104");
        singleRooms.add("105");
        roomTypeToRooms.put("Single", singleRooms);

        Set<String> doubleRooms = new HashSet<>();
        doubleRooms.add("201");
        doubleRooms.add("202");
        doubleRooms.add("203");
        roomTypeToRooms.put("Double", doubleRooms);

        Set<String> suiteRooms = new HashSet<>();
        suiteRooms.add("301");
        suiteRooms.add("302");
        roomTypeToRooms.put("Suite", suiteRooms);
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

    public void decrementRoomCount(String typeName) {
        int count = getAvailableCount(typeName);
        if (count <= 0) {
            throw new IllegalStateException("No rooms available to decrement");
        }
        roomInventory.put(typeName, count - 1);
    }

    public void incrementRoomCount(String typeName) {
        int count = getAvailableCount(typeName);
        // Cap count to maximum physical rooms
        int maxRooms = getPhysicalRoomIds(typeName).size();
        if (count >= maxRooms) {
             // In a real scenario, count shouldn't exceed maximum unless physical rooms are added
             return;
        }
        roomInventory.put(typeName, count + 1);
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

    public Set<String> getPhysicalRoomIds(String typeName) {
        return roomTypeToRooms.getOrDefault(typeName, Collections.emptySet());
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
