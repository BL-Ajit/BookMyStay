package com.bookmystay.services;

import com.bookmystay.models.Reservation;

public class BillingService {
    private static final double DEFAULT_TAX_RATE = 0.12;

    private final double taxRate;

    public BillingService() {
        this.taxRate = DEFAULT_TAX_RATE;
    }

    public BillingService(double taxRate) {
        this.taxRate = taxRate;
    }

    /**
     * Calculate the discount rate based on the number of nights.
     * 10+ nights -> 20% off, 5+ nights -> 10% off, otherwise 0%.
     */
    private double getDiscountRate(int nights) {
        if (nights >= 10) {
            return 0.20;
        } else if (nights >= 5) {
            return 0.10;
        }
        return 0.0;
    }

    /**
     * Calculate the grand total for a confirmed reservation.
     * Grand total = (baseCost - discount) + tax on discounted subtotal.
     */
    public double calculateTotal(Reservation reservation) {
        double baseCost = reservation.getBaseCost();
        double discountRate = getDiscountRate(reservation.getNights());
        double discountAmount = baseCost * discountRate;
        double subtotal = baseCost - discountAmount;
        double taxAmount = subtotal * taxRate;
        return subtotal + taxAmount;
    }

    /**
     * Generate a formatted invoice string for a confirmed reservation.
     */
    public String generateInvoice(Reservation reservation, InventoryService inventoryService) {
        if (reservation.getStatus() != Reservation.Status.CONFIRMED) {
            return "Invoice unavailable — reservation is not confirmed.";
        }

        double baseCost = reservation.getBaseCost();
        int nights = reservation.getNights();
        double pricePerNight = inventoryService.getRoomPrice(reservation.getRoomType());
        double discountRate = getDiscountRate(nights);
        double discountAmount = baseCost * discountRate;
        double subtotal = baseCost - discountAmount;
        double taxAmount = subtotal * taxRate;
        double grandTotal = subtotal + taxAmount;

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("              BookMyStay - INVOICE                \n");
        sb.append("==================================================\n");
        sb.append(String.format("  Reservation ID   : %s%n", reservation.getId()));
        sb.append(String.format("  Guest Name       : %s%n", reservation.getGuestName()));
        sb.append(String.format("  Room Type        : %s%n", reservation.getRoomType()));
        sb.append(String.format("  Room Number      : %s%n", reservation.getAssignedRoomId()));
        sb.append(String.format("  Nights           : %d%n", nights));
        sb.append(String.format("  Price Per Night  : $%.2f%n", pricePerNight));
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("  Base Cost        : $%.2f%n", baseCost));
        if (discountRate > 0) {
            sb.append(String.format("  Discount (%2.0f%%)   : -$%.2f%n", discountRate * 100, discountAmount));
        } else {
            sb.append(String.format("  Discount ( 0%%)   :  $0.00%n"));
        }
        sb.append(String.format("  Subtotal         : $%.2f%n", subtotal));
        sb.append(String.format("  Tax (%2.0f%%)        : $%.2f%n", taxRate * 100, taxAmount));
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("  GRAND TOTAL      : $%.2f%n", grandTotal));
        sb.append("==================================================\n");

        return sb.toString();
    }
}
