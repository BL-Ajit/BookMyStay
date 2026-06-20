package com.bookmystay.services;

import com.bookmystay.models.Reservation;
import java.util.LinkedList;
import java.util.Queue;

public class BookingQueueService {
    private final Queue<Reservation> bookingQueue = new LinkedList<>();

    public void addRequest(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation request cannot be null");
        }
        bookingQueue.offer(reservation);
    }

    public Reservation nextRequest() {
        return bookingQueue.poll();
    }

    public Reservation peekRequest() {
        return bookingQueue.peek();
    }

    public boolean isEmpty() {
        return bookingQueue.isEmpty();
    }

    public int getQueueSize() {
        return bookingQueue.size();
    }

    public Queue<Reservation> getQueue() {
        // Return a copy of the queue for display purposes
        return new LinkedList<>(bookingQueue);
    }
}
