/**
 * CodeAlpha Internship - Task 4: Hotel Reservation System (Console-based)
 * Filename: ConsoleHotelReservation.java
 *
 * Requirements Met:
 * - OOP Structure (Room models, Booking transaction details, HotelManager controller).
 * - Room Search & Vacancy verification filters.
 * - Accurate booking flow with validated contact parameters.
 * - Continuous calculation of stays duration, combined billing invoices, and checkout releases.
 */

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Random;

public class ConsoleHotelReservation {

    static class Room {
        private String roomNumber;
        private String type;
        private double pricePerNight;
        private boolean isAvailable;

        public Room(String roomNumber, String type, double price) {
            this.roomNumber = roomNumber;
            this.type = type;
            this.pricePerNight = price;
            this.isAvailable = true;
        }

        public String getRoomNumber() { return roomNumber; }
        public String getType() { return type; }
        public double getPricePerNight() { return pricePerNight; }
        public boolean isAvailable() { return isAvailable; }
        public void setAvailable(boolean available) { this.isAvailable = available; }
    }

    static class Booking {
        private String bookingId;
        private String roomNumber;
        private String guestName;
        private String guestEmail;
        private int durationNights;
        private double totalBill;
        private String status;

        public Booking(String roomNumber, String name, String email, int nights, double total) {
            this.bookingId = "BK-" + (10000 + new Random().nextInt(90000));
            this.roomNumber = roomNumber;
            this.guestName = name;
            this.guestEmail = email;
            this.durationNights = nights;
            this.totalBill = total;
            this.status = "CONFIRMED";
        }

        public String getBookingId() { return bookingId; }
        public String getRoomNumber() { return roomNumber; }
        public String getGuestName() { return guestName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        @Override
        public String toString() {
            return String.format("[%s] Room %s | Guest: %s (%s) | %d Nights | Total Bill: $%.2f | Status: %s",
                    bookingId, roomNumber, guestName, guestEmail, durationNights, totalBill, status);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Room> hotelRooms = new HashMap<>();
        ArrayList<Booking> ledger = new ArrayList<>();

        hotelRooms.put("101", new Room("101", "Standard", 95.00));
        hotelRooms.put("102", new Room("102", "Standard", 95.00));
        hotelRooms.put("201", new Room("201", "Deluxe", 160.00));
        hotelRooms.put("202", new Room("202", "Deluxe", 160.00));
        hotelRooms.put("301", new Room("301", "Suite", 280.00));
        hotelRooms.put("302", new Room("302", "Suite", 280.00));
        hotelRooms.put("401", new Room("401", "Executive", 450.00));

        System.out.println("===========================================");
        System.out.println("  CODEALPHA - HOTEL RESERVATION SYSTEM CLI ");
        System.out.println("===========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Search Room Vacancies & Tariffs");
            System.out.println("2. Confirm a New Reservation booking");
            System.out.println("3. Checkout Occupant / Process Invoice Payment");
            System.out.println("4. Revoke / Cancel Booking Record");
            System.out.println("5. View Reservation Ledger Audit Archive");
            System.out.println("6. Quit Hotel Portal");
            System.out.print("Select options (1-6): ");

            int choice = -1;
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
            } else {
                scanner.nextLine();
                System.out.println("Invalid input. Choose between 1 and 6.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("\n================= VACANCY INVENTORY =================");
                    System.out.printf("%-8s | %-12s | %-12s | %-12s\n", "Room No", "Category", "Rate/Night", "State");
                    System.out.println("-----------------------------------------------------");
                    for (Room r : hotelRooms.values()) {
                        String statusStr = r.isAvailable() ? "VACANT" : "OCCUPIED";
                        System.out.printf("%-8s | %-12s | $%-11.2f | %-12s\n",
                                r.getRoomNumber(), r.getType(), r.getPricePerNight(), statusStr);
                    }
                    break;

                case 2:
                    System.out.print("\nEnter Room Number to book: ");
                    String targetRoom = scanner.nextLine().trim();
                    if (!hotelRooms.containsKey(targetRoom)) {
                        System.out.println("No such room in inventory.");
                        break;
                    }
                    Room room = hotelRooms.get(targetRoom);
                    if (!room.isAvailable()) {
                        System.out.println("Room " + targetRoom + " is occupied!");
                        break;
                    }
                    System.out.print("Enter Guest Full Name: ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Name cannot be blank.");
                        break;
                    }
                    System.out.print("Enter Guest Email: ");
                    String email = scanner.nextLine().trim();
                    System.out.print("Enter Duration of Stay (Nights): ");
                    int stayNights = -1;
                    if (scanner.hasNextInt()) {
                        stayNights = scanner.nextInt();
                        scanner.nextLine();
                    } else {
                        scanner.nextLine();
                        System.out.println("Invalid input.");
                        break;
                    }
                    if (stayNights <= 0) {
                        System.out.println("Stay duration must be positive.");
                        break;
                    }
                    double totalCharge = room.getPricePerNight() * stayNights;
                    System.out.printf("\nBill: %d nights x $%.2f/night = $%.2f\n",
                            stayNights, room.getPricePerNight(), totalCharge);
                    System.out.print("Confirm reservation? (YES/NO): ");
                    String conf = scanner.nextLine().toUpperCase().trim();
                    if (conf.equals("YES") || conf.equals("Y")) {
                        room.setAvailable(false);
                        Booking newBooking = new Booking(targetRoom, name, email, stayNights, totalCharge);
                        ledger.add(newBooking);
                        System.out.println("Booking confirmed! ID: " + newBooking.getBookingId());
                    } else {
                        System.out.println("Reservation cancelled.");
                    }
                    break;

                case 3:
                    System.out.print("\nEnter Booking ID to checkout (e.g., BK-xxxxx): ");
                    String checkOutId = scanner.nextLine().toUpperCase().trim();
                    Booking matchCo = null;
                    for (Booking b : ledger) {
                        if (b.getBookingId().equals(checkOutId) && b.getStatus().equals("CONFIRMED")) {
                            matchCo = b;
                            break;
                        }
                    }
                    if (matchCo == null) {
                        System.out.println("No matching active booking found.");
                        break;
                    }
                    matchCo.setStatus("CHECKED_OUT");
                    Room coRoom = hotelRooms.get(matchCo.getRoomNumber());
                    if (coRoom != null) coRoom.setAvailable(true);
                    System.out.println("Checkout successful! Room " + matchCo.getRoomNumber() + " is now vacant.");
                    break;

                case 4:
                    System.out.print("\nEnter Booking ID to cancel: ");
                    String cancelId = scanner.nextLine().toUpperCase().trim();
                    Booking matchCancel = null;
                    for (Booking b : ledger) {
                        if (b.getBookingId().equals(cancelId) && b.getStatus().equals("CONFIRMED")) {
                            matchCancel = b;
                            break;
                        }
                    }
                    if (matchCancel == null) {
                        System.out.println("No matching active booking found.");
                        break;
                    }
                    matchCancel.setStatus("CANCELLED");
                    Room targetR = hotelRooms.get(matchCancel.getRoomNumber());
                    if (targetR != null) targetR.setAvailable(true);
                    System.out.println("Booking cancelled successfully.");
                    break;

                case 5:
                    System.out.println("\n================= RESERVATION LEDGER =================");
                    if (ledger.isEmpty()) {
                        System.out.println("No bookings yet.");
                    } else {
                        for (Booking b : ledger) {
                            System.out.println(b);
                        }
                    }
                    break;

                case 6:
                    running = false;
                    System.out.println("Goodbye! Thank you for using CodeAlpha Hotel Portal.");
                    break;

                default:
                    System.out.println("Invalid choice. Pick between 1-6.");
            }
        }
        scanner.close();
    }
}
