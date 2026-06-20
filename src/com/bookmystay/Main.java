package com.bookmystay;

import com.bookmystay.models.Reservation;
import com.bookmystay.services.InventoryService;
import com.bookmystay.services.BookingQueueService;
import java.util.Scanner;

public class Main {
    private static final InventoryService inventoryService = new InventoryService();
    private static final BookingQueueService bookingQueueService = new BookingQueueService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Initialize default count for demo
        inventoryService.updateRoomCount("Single", 10);
        inventoryService.updateRoomCount("Double", 5);
        inventoryService.updateRoomCount("Suite", 2);

        System.out.println("=================================================");
        System.out.println("     Welcome to BookMyStay Hotel Booking App     ");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();
            System.out.println();

            switch (input) {
                case "1":
                    viewInventory();
                    break;
                case "2":
                    updateInventoryCount();
                    break;
                case "3":
                    updateRoomPrice();
                    break;
                case "4":
                    searchAvailableRooms();
                    break;
                case "5":
                    submitBookingRequest();
                    break;
                case "6":
                    viewBookingQueue();
                    break;
                case "7":
                    System.out.println("Thank you for using BookMyStay! Goodbye.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("--- Hotel Inventory Management Menu ---");
        System.out.println("1. View Room Inventory & Prices");
        System.out.println("2. Update Room Count");
        System.out.println("3. Update Room Price");
        System.out.println("4. Search Available Rooms");
        System.out.println("5. Submit Booking Request (Queue)");
        System.out.println("6. View Pending Booking Queue");
        System.out.println("7. Exit");
    }

    private static void viewInventory() {
        System.out.println("--- Current Room Inventory ---");
        System.out.printf("%-15s | %-15s | %-10s%n", "Room Type", "Price Per Night", "Available Count");
        System.out.println("----------------------------------------------");
        for (String type : inventoryService.getInventory().keySet()) {
            double price = inventoryService.getRoomPrice(type);
            int count = inventoryService.getAvailableCount(type);
            System.out.printf("%-15s | $%-14.2f | %-10d%n", type, price, count);
        }
    }

    private static void searchAvailableRooms() {
        System.out.println("--- Available Rooms Search ---");
        java.util.Map<String, Integer> available = inventoryService.getAvailableRooms();
        if (available.isEmpty()) {
            System.out.println("No rooms are currently available.");
            return;
        }
        System.out.printf("%-15s | %-15s | %-10s | %-30s%n", "Room Type", "Price Per Night", "Available", "Amenities");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (String type : available.keySet()) {
            double price = inventoryService.getRoomPrice(type);
            int count = available.get(type);
            java.util.List<String> amenities = inventoryService.getAmenities(type);
            System.out.printf("%-15s | $%-14.2f | %-10d | %-30s%n", type, price, count, String.join(", ", amenities));
        }
    }

    private static void updateInventoryCount() {
        System.out.print("Enter Room Type (Single/Double/Suite): ");
        String type = scanner.nextLine().trim();
        if (!inventoryService.hasRoomType(type)) {
            System.out.println("Error: Invalid room type.");
            return;
        }

        System.out.print("Enter New Count: ");
        try {
            int count = Integer.parseInt(scanner.nextLine().trim());
            inventoryService.updateRoomCount(type, count);
            System.out.println("Inventory updated successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updateRoomPrice() {
        System.out.print("Enter Room Type (Single/Double/Suite): ");
        String type = scanner.nextLine().trim();
        if (!inventoryService.hasRoomType(type)) {
            System.out.println("Error: Invalid room type.");
            return;
        }

        System.out.print("Enter New Price: ");
        try {
            double price = Double.parseDouble(scanner.nextLine().trim());
            inventoryService.updateRoomPrice(type, price);
            System.out.println("Room price updated successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid price format.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void submitBookingRequest() {
        System.out.println("--- Submit Booking Request ---");
        System.out.print("Enter Guest Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Error: Name cannot be empty.");
            return;
        }

        System.out.print("Enter Room Type (Single/Double/Suite): ");
        String type = scanner.nextLine().trim();
        if (!inventoryService.hasRoomType(type)) {
            System.out.println("Error: Invalid room type.");
            return;
        }

        System.out.print("Enter Number of Nights: ");
        try {
            int nights = Integer.parseInt(scanner.nextLine().trim());
            if (nights <= 0) {
                System.out.println("Error: Nights must be at least 1.");
                return;
            }
            Reservation reservation = new Reservation(name, type, nights);
            bookingQueueService.addRequest(reservation);
            System.out.println("Booking request queued successfully! Reservation ID: " + reservation.getId());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format.");
        }
    }

    private static void viewBookingQueue() {
        System.out.println("--- Pending Booking Queue (First-Come-First-Served) ---");
        if (bookingQueueService.isEmpty()) {
            System.out.println("No pending booking requests in queue.");
            return;
        }
        int index = 1;
        for (Reservation reservation : bookingQueueService.getQueue()) {
            System.out.printf("%d. [ID: %s] Guest: %-15s | Room Type: %-8s | Nights: %-2d | Status: %s%n", 
                index++, reservation.getId(), reservation.getGuestName(), 
                reservation.getRoomType(), reservation.getNights(), reservation.getStatus());
        }
    }
}
