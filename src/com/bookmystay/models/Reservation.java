package com.bookmystay.models;

import java.util.UUID;

public class Reservation {
    public enum Status {
        PENDING, CONFIRMED, REJECTED, CANCELLED
    }

    private final String id;
    private final String guestName;
    private final String roomType;
    private final int nights;
    private Status status;
    private String assignedRoomId;
    private double baseCost;

    public Reservation(String guestName, String roomType, int nights) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.guestName = guestName;
        this.roomType = roomType;
        this.nights = nights;
        this.status = Status.PENDING;
        this.assignedRoomId = null;
        this.baseCost = 0.0;
    }

    public String getId() {
        return id;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNights() {
        return nights;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getAssignedRoomId() {
        return assignedRoomId;
    }

    public void setAssignedRoomId(String assignedRoomId) {
        this.assignedRoomId = assignedRoomId;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        this.baseCost = baseCost;
    }

    @Override
    public String toString() {
        return String.format("Reservation[ID=%s, Guest=%s, Type=%s, Nights=%d, Status=%s, Room=%s]", 
            id, guestName, roomType, nights, status, assignedRoomId == null ? "None" : assignedRoomId);
    }
}
