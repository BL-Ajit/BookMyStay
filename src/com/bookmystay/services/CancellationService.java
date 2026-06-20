package com.bookmystay.services;

import com.bookmystay.models.Reservation;
import java.util.HashMap;
import java.util.Map;

public class CancellationService {
    // Reservation ID -> Cancelled Reservation record
    private final Map<String, Reservation> cancelledReservations = new HashMap<>();

    /**
     * Cancel a confirmed reservation.
     * Releases the assigned room, sets status to CANCELLED, and returns the refund amount (100% of base cost).
     *
     * @return the refund amount, or 0.0 if the reservation cannot be cancelled
     */
    public double cancelReservation(Reservation reservation, BookingService bookingService, InventoryService inventoryService) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }

        if (reservation.getStatus() != Reservation.Status.CONFIRMED) {
            throw new IllegalStateException(
                "Only confirmed reservations can be cancelled. Current status: " + reservation.getStatus());
        }

        // Calculate refund (100% of base cost)
        double refundAmount = reservation.getBaseCost();

        // Release the physical room back to inventory
        String roomId = reservation.getAssignedRoomId();
        String roomType = reservation.getRoomType();
        bookingService.releaseRoom(roomId, roomType, inventoryService);

        // Update reservation status
        reservation.setStatus(Reservation.Status.CANCELLED);

        // Store the cancellation record
        cancelledReservations.put(reservation.getId(), reservation);

        return refundAmount;
    }

    /**
     * Retrieve a cancelled reservation by ID.
     */
    public Reservation getCancelledReservation(String reservationId) {
        return cancelledReservations.get(reservationId);
    }

    /**
     * Get the total number of cancellations.
     */
    public int getCancellationCount() {
        return cancelledReservations.size();
    }

    /**
     * Check if a reservation has been cancelled.
     */
    public boolean isCancelled(String reservationId) {
        return cancelledReservations.containsKey(reservationId);
    }
}
