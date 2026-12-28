package com.utrs.ui;

import com.utrs.model.*;
import com.utrs.service.UTRSService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Scanner;

/**
 * Universal Travel Reservation System (UTRS) - Console Application
 */
public class UTRSApplication {

    private static final UTRSService service = new UTRSService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("   UNIVERSAL TRAVEL RESERVATION SYSTEM (UTRS) - DBMS");
        System.out.println("==========================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> managePassengers();
                    case "2" -> manageTransportSystems();
                    case "3" -> manageTrips();
                    case "4" -> viewAvailableSeats();
                    case "5" -> createBooking();
                    case "6" -> searchOrManageBookings();
                    case "7" -> runDbmsTransactionDemo();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting UTRS. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                System.err.println("[DB ERROR] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[INPUT ERROR] " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Passenger Registration & Management");
        System.out.println("2. Transportation System Management");
        System.out.println("3. Trip Management & Available Trips");
        System.out.println("4. View Available Seats for a Trip");
        System.out.println("5. Create Travel Booking (with Class & Food Preference)");
        System.out.println("6. Search Bookings, Update Food Preference, or Cancel");
        System.out.println("7. Demonstrate JDBC Transaction, Savepoint & Rollback");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void managePassengers() throws SQLException {
        System.out.println("\n--- PASSENGER MANAGEMENT ---");
        System.out.println("1. List All  2. Add  3. Update Contact  4. Delete  5. Search");
        System.out.print("Choice: ");
        String ch = scanner.nextLine().trim();
        switch (ch) {
            case "1" -> service.listPassengers().forEach(System.out::println);
            case "2" -> {
                System.out.print("Full Name: "); String name = scanner.nextLine();
                System.out.print("Email: "); String email = scanner.nextLine();
                System.out.print("Phone: "); String phone = scanner.nextLine();
                System.out.print("Gender (MALE/FEMALE/OTHER): "); String gender = scanner.nextLine().toUpperCase();
                System.out.print("DOB (YYYY-MM-DD): "); Date dob = Date.valueOf(scanner.nextLine());
                System.out.print("ID Proof (PASSPORT/NATIONAL_ID/DRIVING_LICENSE/AADHAAR): "); String idType = scanner.nextLine().toUpperCase();
                System.out.print("ID Number: "); String idNum = scanner.nextLine();
                System.out.print("Address: "); String addr = scanner.nextLine();
                int id = service.registerPassenger(new Passenger(name, email, phone, gender, dob, idType, idNum, addr));
                System.out.println("Passenger registered with ID: " + id);
            }
            case "3" -> {
                System.out.print("Passenger ID: "); int id = Integer.parseInt(scanner.nextLine());
                System.out.print("New Email: "); String email = scanner.nextLine();
                System.out.print("New Phone: "); String phone = scanner.nextLine();
                System.out.print("New Address: "); String addr = scanner.nextLine();
                System.out.println(service.updatePassengerContact(id, email, phone, addr) ? "Updated." : "Not found.");
            }
            case "4" -> {
                System.out.print("Passenger ID to delete: "); int id = Integer.parseInt(scanner.nextLine());
                System.out.println(service.deletePassenger(id) ? "Deleted." : "Not found.");
            }
            case "5" -> {
                System.out.print("Search keyword (name/email/phone): ");
                service.searchPassengers(scanner.nextLine()).forEach(System.out::println);
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private static void manageTransportSystems() throws SQLException {
        System.out.println("\n--- TRANSPORTATION SYSTEMS ---");
        System.out.println("1. List All  2. Add Transport  3. Update Status");
        System.out.print("Choice: ");
        String ch = scanner.nextLine().trim();
        switch (ch) {
            case "1" -> service.listTransportSystems().forEach(System.out::println);
            case "2" -> {
                System.out.print("Code (e.g. FL-505): "); String code = scanner.nextLine();
                System.out.print("Name: "); String name = scanner.nextLine();
                System.out.print("Type (FLIGHT/TRAIN/BUS/FERRY): "); String type = scanner.nextLine().toUpperCase();
                System.out.print("Operator: "); String op = scanner.nextLine();
                System.out.print("Capacity: "); int cap = Integer.parseInt(scanner.nextLine());
                int id = service.addTransportSystem(new TransportSystem(code, name, type, op, cap, "ACTIVE"));
                System.out.println("Added transport system ID: " + id);
            }
            case "3" -> {
                System.out.print("Transport ID: "); int id = Integer.parseInt(scanner.nextLine());
                System.out.print("Status (ACTIVE/MAINTENANCE/INACTIVE): "); String status = scanner.nextLine().toUpperCase();
                System.out.println(service.updateTransportStatus(id, status) ? "Status updated." : "Not found.");
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private static void manageTrips() throws SQLException {
        System.out.println("\n--- TRIP MANAGEMENT ---");
        System.out.println("1. Display Available Trips  2. Schedule New Trip");
        System.out.print("Choice: ");
        String ch = scanner.nextLine().trim();
        if ("1".equals(ch)) {
            service.listAvailableTrips().forEach(System.out::println);
        } else if ("2".equals(ch)) {
            System.out.print("Transport ID: "); int tid = Integer.parseInt(scanner.nextLine());
            System.out.print("Trip Code: "); String code = scanner.nextLine();
            System.out.print("Origin: "); String orig = scanner.nextLine();
            System.out.print("Destination: "); String dest = scanner.nextLine();
            System.out.print("Departure (YYYY-MM-DD HH:MM:SS): "); Timestamp dep = Timestamp.valueOf(scanner.nextLine());
            System.out.print("Arrival (YYYY-MM-DD HH:MM:SS): "); Timestamp arr = Timestamp.valueOf(scanner.nextLine());
            System.out.print("Base Fare: "); BigDecimal fare = new BigDecimal(scanner.nextLine());
            int id = service.scheduleTrip(new Trip(tid, code, orig, dest, dep, arr, fare));
            System.out.println("Scheduled Trip ID: " + id);
        }
    }

    private static void viewAvailableSeats() throws SQLException {
        System.out.print("Enter Trip ID: ");
        int tripId = Integer.parseInt(scanner.nextLine());
        List<Seat> seats = service.getAvailableSeats(tripId);
        if (seats.isEmpty()) {
            System.out.println("No available seats found for Trip ID " + tripId);
        } else {
            seats.forEach(System.out::println);
        }
    }

    private static void createBooking() throws SQLException {
        System.out.print("Passenger ID: "); int pid = Integer.parseInt(scanner.nextLine());
        System.out.print("Trip ID: "); int tid = Integer.parseInt(scanner.nextLine());
        System.out.println("Available seats for Trip " + tid + ":");
        service.getAvailableSeats(tid).forEach(System.out::println);
        System.out.print("Select Seat ID: "); int sid = Integer.parseInt(scanner.nextLine());
        System.out.print("Food Preference (NONE/VEG/NON_VEG/VEGAN/JAIN/GLUTEN_FREE): ");
        String food = scanner.nextLine().toUpperCase();

        Booking b = service.bookTicket(pid, tid, sid, food);
        System.out.println("BOOKING CONFIRMED! Ref: " + b.getBookingReference() + " | Total Fare: " + b.getTotalFare());
    }

    private static void searchOrManageBookings() throws SQLException {
        System.out.println("1. List All Bookings  2. Search by Passenger  3. Update Food Preference  4. Cancel Booking");
        System.out.print("Choice: ");
        String ch = scanner.nextLine().trim();
        switch (ch) {
            case "1" -> service.listAllBookings().forEach(System.out::println);
            case "2" -> {
                System.out.print("Passenger name/email/phone: ");
                service.searchBookingsByPassenger(scanner.nextLine()).forEach(System.out::println);
            }
            case "3" -> {
                System.out.print("Booking Reference: "); String ref = scanner.nextLine();
                System.out.print("New Food Preference (NONE/VEG/NON_VEG/VEGAN/JAIN/GLUTEN_FREE): ");
                String food = scanner.nextLine().toUpperCase();
                System.out.println(service.updateFoodPreference(ref, food) ? "Updated." : "Booking not found or not confirmed.");
            }
            case "4" -> {
                System.out.print("Booking Reference to Cancel: ");
                service.cancelTicket(scanner.nextLine());
                System.out.println("Booking cancelled successfully.");
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private static void runDbmsTransactionDemo() throws SQLException {
        System.out.println("\n--- JDBC TRANSACTION / SAVEPOINT / ROLLBACK DEMO ---");
        System.out.println(service.runTransactionDemo());
    }
}
