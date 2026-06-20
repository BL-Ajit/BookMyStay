package com.bookmystay;

import com.bookmystay.models.Reservation;
import com.bookmystay.services.InventoryService;
import com.bookmystay.services.BookingQueueService;
import com.bookmystay.services.BookingService;
import com.bookmystay.services.BillingService;
import java.util.Set;

public class TestRunner {
    private static int totalTests = 0;
    private static int passedTests = 0;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("          Running BookMyStay Test Suite          ");
        System.out.println("=================================================");

        runTest("testRoomInventoryInitialization", TestRunner::testRoomInventoryInitialization);
        runTest("testUpdateRoomCount", TestRunner::testUpdateRoomCount);
        runTest("testUpdateRoomPrice", TestRunner::testUpdateRoomPrice);
        runTest("testInvalidRoomTypeUpdates", TestRunner::testInvalidRoomTypeUpdates);
        runTest("testRoomSearchAndAvailabilityCheck", TestRunner::testRoomSearchAndAvailabilityCheck);
        runTest("testBookingQueueFIFOBehavior", TestRunner::testBookingQueueFIFOBehavior);
        runTest("testReservationRoomAllocation", TestRunner::testReservationRoomAllocation);
        runTest("testBillingCalculation", TestRunner::testBillingCalculation);
        runTest("testInvoiceGeneration", TestRunner::testInvoiceGeneration);

        System.out.println("=================================================");
        System.out.printf("Test Summary: %d/%d Passed.%n", passedTests, totalTests);
        System.out.println("=================================================");

        if (passedTests < totalTests) {
            System.exit(1);
        } else {
            System.exit(0);
        }
    }

    private interface TestMethod {
        void run() throws Exception;
    }

    private static void runTest(String testName, TestMethod method) {
        totalTests++;
        try {
            method.run();
            System.out.println("[PASS] " + testName);
            passedTests++;
        } catch (Throwable e) {
            System.err.println("[FAIL] " + testName + " - " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(String.format("%s. Expected: [%s] but got: [%s]", message, expected, actual));
        }
    }

    private static void testRoomInventoryInitialization() {
        InventoryService inventory = new InventoryService();
        
        // Assert initial counts (Default sizes are: Single=5, Double=3, Suite=2)
        assertEquals(5, inventory.getAvailableCount("Single"), "Single room count should start at 5");
        assertEquals(3, inventory.getAvailableCount("Double"), "Double room count should start at 3");
        assertEquals(2, inventory.getAvailableCount("Suite"), "Suite room count should start at 2");

        // Assert initial prices
        assertEquals(100.0, inventory.getRoomPrice("Single"), "Single room default price should be 100");
        assertEquals(150.0, inventory.getRoomPrice("Double"), "Double room default price should be 150");
        assertEquals(250.0, inventory.getRoomPrice("Suite"), "Suite room default price should be 250");
    }

    private static void testUpdateRoomCount() {
        InventoryService inventory = new InventoryService();
        inventory.updateRoomCount("Single", 5);
        assertEquals(5, inventory.getAvailableCount("Single"), "Single count should update to 5");

        inventory.updateRoomCount("Single", 12);
        assertEquals(12, inventory.getAvailableCount("Single"), "Single count should update to 12");
    }

    private static void testUpdateRoomPrice() {
        InventoryService inventory = new InventoryService();
        inventory.updateRoomPrice("Double", 175.5);
        assertEquals(175.5, inventory.getRoomPrice("Double"), "Double price should update to 175.5");
    }

    private static void testInvalidRoomTypeUpdates() {
        InventoryService inventory = new InventoryService();
        
        // Try updating non-existent room type count
        try {
            inventory.updateRoomCount("Deluxe", 5);
            throw new AssertionError("Should throw exception for invalid room type count update");
        } catch (IllegalArgumentException e) {
            // Expected
        }

        // Try updating non-existent room type price
        try {
            inventory.updateRoomPrice("Deluxe", 300.0);
            throw new AssertionError("Should throw exception for invalid room type price update");
        } catch (IllegalArgumentException e) {
            // Expected
        }

        // Try setting negative count
        try {
            inventory.updateRoomCount("Single", -1);
            throw new AssertionError("Should throw exception for negative count update");
        } catch (IllegalArgumentException e) {
            // Expected
        }

        // Try setting negative price
        try {
            inventory.updateRoomPrice("Single", -50.0);
            throw new AssertionError("Should throw exception for negative price update");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    private static void testRoomSearchAndAvailabilityCheck() {
        InventoryService inventory = new InventoryService();
        
        // Setup initial availability
        inventory.updateRoomCount("Single", 5);
        inventory.updateRoomCount("Double", 0); // Mark double unavailable
        
        assertEquals(true, inventory.isRoomAvailable("Single"), "Single room should be available");
        assertEquals(false, inventory.isRoomAvailable("Double"), "Double room should not be available");

        java.util.Map<String, Integer> available = inventory.getAvailableRooms();
        assertEquals(2, available.size(), "Should have exactly 2 available room types (Single & Suite)");
    }

    private static void testBookingQueueFIFOBehavior() {
        BookingQueueService queueService = new BookingQueueService();
        
        assertEquals(true, queueService.isEmpty(), "Queue should be empty initially");

        Reservation req1 = new Reservation("Alice", "Single", 3);
        Reservation req2 = new Reservation("Bob", "Suite", 2);

        queueService.addRequest(req1);
        queueService.addRequest(req2);

        assertEquals(req1, queueService.nextRequest(), "First dequeued request must be Alice");
        assertEquals(req2, queueService.nextRequest(), "Second dequeued request must be Bob");
    }

    private static void testReservationRoomAllocation() {
        InventoryService inventory = new InventoryService();
        BookingQueueService queue = new BookingQueueService();
        BookingService booking = new BookingService();

        // Enqueue 6 requests for Single rooms (We only have 5 single physical rooms)
        for (int i = 1; i <= 6; i++) {
            queue.addRequest(new Reservation("Guest " + i, "Single", 2));
        }

        // Process all
        booking.processAllRequests(queue, inventory);

        // Verify that the first 5 requests are CONFIRMED and the 6th is REJECTED
        Set<String> bookedRooms = booking.getBookedRoomIds();
        assertEquals(5, bookedRooms.size(), "Exactly 5 physical single rooms should be booked");
        assertEquals(0, inventory.getAvailableCount("Single"), "Available single room count should be 0");

        // Verify allocated rooms are unique
        java.util.Map<String, Set<String>> assigned = booking.getAssignedRooms();
        assertEquals(5, assigned.get("Single").size(), "5 rooms assigned to type Single");

        // Verify individual allocation details
        // Since we can't easily retrieve processed objects directly from booking service (they are dequeued),
        // we can test processNextRequest directly
        InventoryService inventory2 = new InventoryService();
        BookingQueueService queue2 = new BookingQueueService();
        BookingService booking2 = new BookingService();

        Reservation res1 = new Reservation("Alice", "Single", 3);
        Reservation res2 = new Reservation("Bob", "Single", 2);

        queue2.addRequest(res1);
        queue2.addRequest(res2);

        Reservation processed1 = booking2.processNextRequest(queue2, inventory2);
        Reservation processed2 = booking2.processNextRequest(queue2, inventory2);

        assertEquals(Reservation.Status.CONFIRMED, processed1.getStatus(), "Alice should be confirmed");
        assertEquals(Reservation.Status.CONFIRMED, processed2.getStatus(), "Bob should be confirmed");
        
        assertEquals(true, processed1.getAssignedRoomId() != null, "Alice should have a room ID");
        assertEquals(true, processed2.getAssignedRoomId() != null, "Bob should have a room ID");
        assertEquals(false, processed1.getAssignedRoomId().equals(processed2.getAssignedRoomId()), "Alice and Bob must get different room numbers");
        
        assertEquals(3, inventory2.getAvailableCount("Single"), "Available rooms should be 3 (5 - 2)");

        // 3 more bookings to exhaust Single rooms
        booking2.processNextRequest(queue2, inventory2); // empty queue, null returned
        
        queue2.addRequest(new Reservation("C", "Single", 1));
        queue2.addRequest(new Reservation("D", "Single", 1));
        queue2.addRequest(new Reservation("E", "Single", 1));
        queue2.addRequest(new Reservation("F", "Single", 1)); // This 6th one should overflow

        Reservation pc = booking2.processNextRequest(queue2, inventory2); // C -> Confirmed
        Reservation pd = booking2.processNextRequest(queue2, inventory2); // D -> Confirmed
        Reservation pe = booking2.processNextRequest(queue2, inventory2); // E -> Confirmed
        Reservation pf = booking2.processNextRequest(queue2, inventory2); // F -> Rejected

        assertEquals(Reservation.Status.CONFIRMED, pc.getStatus(), "C should be confirmed");
        assertEquals(Reservation.Status.CONFIRMED, pd.getStatus(), "D should be confirmed");
        assertEquals(Reservation.Status.CONFIRMED, pe.getStatus(), "E should be confirmed");
        assertEquals(Reservation.Status.REJECTED, pf.getStatus(), "F should be rejected");
        assertEquals(null, pf.getAssignedRoomId(), "F should not have any assigned room ID");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testBillingCalculation() {
        BillingService billing = new BillingService(); // default 12% tax
        InventoryService inventory = new InventoryService();
        BookingQueueService queue = new BookingQueueService();
        BookingService bookingService = new BookingService();

        // --- No discount case (3 nights, Single @ $100/night) ---
        Reservation res1 = new Reservation("Alice", "Single", 3);
        queue.addRequest(res1);
        bookingService.processNextRequest(queue, inventory);
        assertEquals(Reservation.Status.CONFIRMED, res1.getStatus(), "res1 should be confirmed");
        assertEquals(300.0, res1.getBaseCost(), "Base cost should be 300");
        // No discount: subtotal = 300, tax = 300 * 0.12 = 36, total = 336
        double total1 = billing.calculateTotal(res1);
        assertEquals(336.0, total1, "Grand total for 3-night stay should be 336.0");

        // --- 10% discount case (5 nights, Single @ $100/night) ---
        Reservation res2 = new Reservation("Bob", "Single", 5);
        queue.addRequest(res2);
        bookingService.processNextRequest(queue, inventory);
        assertEquals(Reservation.Status.CONFIRMED, res2.getStatus(), "res2 should be confirmed");
        assertEquals(500.0, res2.getBaseCost(), "Base cost should be 500");
        // 10% discount: discount = 50, subtotal = 450, tax = 450 * 0.12 = 54, total = 504
        double total2 = billing.calculateTotal(res2);
        assertEquals(504.0, total2, "Grand total for 5-night stay should be 504.0");

        // --- 20% discount case (10 nights, Single @ $100/night) ---
        Reservation res3 = new Reservation("Charlie", "Single", 10);
        queue.addRequest(res3);
        bookingService.processNextRequest(queue, inventory);
        assertEquals(Reservation.Status.CONFIRMED, res3.getStatus(), "res3 should be confirmed");
        assertEquals(1000.0, res3.getBaseCost(), "Base cost should be 1000");
        // 20% discount: discount = 200, subtotal = 800, tax = 800 * 0.12 = 96, total = 896
        double total3 = billing.calculateTotal(res3);
        assertEquals(896.0, total3, "Grand total for 10-night stay should be 896.0");
    }

    private static void testInvoiceGeneration() {
        BillingService billing = new BillingService();
        InventoryService inventory = new InventoryService();
        BookingQueueService queue = new BookingQueueService();
        BookingService bookingService = new BookingService();

        Reservation res = new Reservation("Diana", "Double", 7);
        queue.addRequest(res);
        bookingService.processNextRequest(queue, inventory);
        assertEquals(Reservation.Status.CONFIRMED, res.getStatus(), "Reservation should be confirmed");

        String invoice = billing.generateInvoice(res, inventory);
        assertTrue(invoice != null, "Invoice should not be null");
        assertTrue(!invoice.isEmpty(), "Invoice should not be empty");
        assertTrue(invoice.contains("Diana"), "Invoice should contain guest name");
        assertTrue(invoice.contains("Double"), "Invoice should contain room type");
        assertTrue(invoice.contains("GRAND TOTAL"), "Invoice should contain GRAND TOTAL line");
        // Base cost = 7 * 150 = 1050, 10% discount = 105, subtotal = 945, tax = 113.40, total = 1058.40
        assertTrue(invoice.contains("$1050.00"), "Invoice should contain base cost $1050.00");
        assertTrue(invoice.contains("$1058.40"), "Invoice should contain grand total $1058.40");
    }
}
