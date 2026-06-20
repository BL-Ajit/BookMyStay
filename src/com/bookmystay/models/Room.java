package com.bookmystay.models;

public class Room {
    private final String id;
    private final String typeName;

    public Room(String id, String typeName) {
        this.id = id;
        this.typeName = typeName;
    }

    public String getId() {
        return id;
    }

    public String getTypeName() {
        return typeName;
    }

    @Override
    public String toString() {
        return "Room " + id + " (" + typeName + ")";
    }
}
