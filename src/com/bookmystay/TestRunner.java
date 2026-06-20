package com.bookmystay;

import com.bookmystay.models.Reservation;
import com.bookmystay.services.InventoryService;
import com.bookmystay.services.BookingQueueService;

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
        if (!expected.equals(actual)) {
            throw new AssertionError(String.format("%s. Expected: [%s] but got: [%s]", message, expected, actual));
        }
    }

    private static void testRoomInventoryInitialization() {
        InventoryService inventory = new InventoryService();
        
        // Assert initial counts are 0 before updates
        assertEquals(0, inventory.getAvailableCount("Single"), "Single room count should start at 0");
        assertEquals(0, inventory.getAvailableCount("Double"), "Double room count should start at 0");
        assertEquals(0, inventory.getAvailableCount("Suite"), "Suite room count should start at 0");

        // Assert initial prices are correct from default RoomType values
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
        
        // Initially, all rooms have count 0, so they are not available and search should be empty
        assertEquals(false, inventory.isRoomAvailable("Single"), "Single room should not be available initially");
        assertEquals(0, inventory.getAvailableRooms().size(), "Available rooms map should be empty");

        // Increase counts
        inventory.updateRoomCount("Single", 5);
        inventory.updateRoomCount("Suite", 2);

        assertEquals(true, inventory.isRoomAvailable("Single"), "Single room should be available now");
        assertEquals(false, inventory.isRoomAvailable("Double"), "Double room should still not be available");
        assertEquals(true, inventory.isRoomAvailable("Suite"), "Suite room should be available now");

        java.util.Map<String, Integer> available = inventory.getAvailableRooms();
        assertEquals(2, available.size(), "Should have exactly 2 available room types");
        assertEquals(5, (int) available.get("Single"), "Available Single room count should be 5");
        assertEquals(2, (int) available.get("Suite"), "Available Suite room count should be 2");

        // Check amenities retrieval
        java.util.List<String> singleAmenities = inventory.getAmenities("Single");
        assertEquals(true, singleAmenities.contains("Wi-Fi"), "Single room should have Wi-Fi");
        assertEquals(true, singleAmenities.contains("TV"), "Single room should have TV");
        assertEquals(false, singleAmenities.contains("Jacuzzi"), "Single room should not have Jacuzzi");

        java.util.List<String> suiteAmenities = inventory.getAmenities("Suite");
        assertEquals(true, suiteAmenities.contains("Jacuzzi"), "Suite room should have Jacuzzi");
    }

    private static void testBookingQueueFIFOBehavior() {
        BookingQueueService queueService = new BookingQueueService();
        
        assertEquals(true, queueService.isEmpty(), "Queue should be empty initially");
        assertEquals(0, queueService.getQueueSize(), "Queue size should be 0");

        Reservation req1 = new Reservation("Alice", "Single", 3);
        Reservation req2 = new Reservation("Bob", "Suite", 2);
        Reservation req3 = new Reservation("Charlie", "Double", 5);

        // Verify ID generation
        assertEquals(true, req1.getId() != null && req1.getId().length() == 8, "Reservation ID should be a unique 8-character string");
        assertEquals(false, req1.getId().equals(req2.getId()), "Reservation IDs must be unique");

        // Enqueue
        queueService.addRequest(req1);
        queueService.addRequest(req2);
        queueService.addRequest(req3);

        assertEquals(false, queueService.isEmpty(), "Queue should not be empty");
        assertEquals(3, queueService.getQueueSize(), "Queue size should be 3");
        assertEquals(req1, queueService.peekRequest(), "Peek should return the first enqueued request (Alice)");

        // Dequeue and assert FIFO order
        assertEquals(req1, queueService.nextRequest(), "First dequeued request must be Alice");
        assertEquals(2, queueService.getQueueSize(), "Queue size should be 2");

        assertEquals(req2, queueService.nextRequest(), "Second dequeued request must be Bob");
        assertEquals(1, queueService.getQueueSize(), "Queue size should be 1");

        assertEquals(req3, queueService.nextRequest(), "Third dequeued request must be Charlie");
        assertEquals(0, queueService.getQueueSize(), "Queue size should be 0");
        assertEquals(true, queueService.isEmpty(), "Queue should be empty now");
    }
}
