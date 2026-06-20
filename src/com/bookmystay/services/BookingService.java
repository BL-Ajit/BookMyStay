package com.bookmystay.services;

import com.bookmystay.models.Reservation;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BookingService {
    // Unique set of all currently booked room IDs (e.g. "101", "201")
    private final Set<String> bookedRoomIds = new HashSet<>();

    // Room Type -> Set of currently booked room IDs for that type
    private final Map<String, Set<String>> assignedRooms = new HashMap<>();

    public BookingService() {
        assignedRooms.put("Single", new HashSet<>());
        assignedRooms.put("Double", new HashSet<>());
        assignedRooms.put("Suite", new HashSet<>());
    }

    /**
     * Dequeue and process the next reservation request from the queue.
     */
    public synchronized Reservation processNextRequest(BookingQueueService queueService, InventoryService inventoryService) {
        if (queueService.isEmpty()) {
            return null;
        }

        Reservation request = queueService.nextRequest();
        String roomType = request.getRoomType();

        // 1. Check if room is available in inventory
        if (!inventoryService.isRoomAvailable(roomType)) {
            request.setStatus(Reservation.Status.REJECTED);
            return request;
        }

        // 2. Find an unbooked physical room ID of this type
        Set<String> physicalRoomIds = inventoryService.getPhysicalRoomIds(roomType);
        String assignedRoomId = null;
        for (String roomId : physicalRoomIds) {
            if (!bookedRoomIds.contains(roomId)) {
                assignedRoomId = roomId;
                break;
            }
        }

        // 3. Allocate the room if found, otherwise reject
        if (assignedRoomId != null) {
            // Book the room ID
            bookedRoomIds.add(assignedRoomId);
            assignedRooms.get(roomType).add(assignedRoomId);

            // Update reservation status and details
            request.setAssignedRoomId(assignedRoomId);
            request.setStatus(Reservation.Status.CONFIRMED);
            
            double pricePerNight = inventoryService.getRoomPrice(roomType);
            request.setBaseCost(request.getNights() * pricePerNight);

            // Decrement the inventory count
            inventoryService.decrementRoomCount(roomType);
        } else {
            // This case shouldn't theoretically happen if inventory counts match available physical rooms,
            // but serves as a defensive check.
            request.setStatus(Reservation.Status.REJECTED);
        }

        return request;
    }

    /**
     * Process all pending requests in the queue.
     */
    public void processAllRequests(BookingQueueService queueService, InventoryService inventoryService) {
        while (!queueService.isEmpty()) {
            processNextRequest(queueService, inventoryService);
        }
    }

    public boolean isRoomBooked(String roomId) {
        return bookedRoomIds.contains(roomId);
    }

    public Set<String> getBookedRoomIds() {
        return new HashSet<>(bookedRoomIds);
    }

    public Map<String, Set<String>> getAssignedRooms() {
        Map<String, Set<String>> copy = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : assignedRooms.entrySet()) {
            copy.put(entry.getKey(), new HashSet<>(entry.getValue()));
        }
        return copy;
    }

    // Helper to release booking for cancellation (Use Case 6 preparation)
    protected synchronized void releaseRoom(String roomId, String roomType, InventoryService inventoryService) {
        if (bookedRoomIds.remove(roomId)) {
            assignedRooms.get(roomType).remove(roomId);
            inventoryService.incrementRoomCount(roomType);
        }
    }
}
