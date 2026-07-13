import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static AuthenticationService authService = new AuthenticationService();
    private static RentalService rentalService = new RentalService();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=================================================");
        System.out.println("   WELCOME TO THE VEHICLE RENTAL SYSTEM (VRS)    ");
        System.out.println("=================================================");

        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Login");
            System.out.println("2. Register Renter");
            System.out.println("3. Exit");
            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    handleLogin(scanner);
                    break;
                case 2:
                    handleRegister(scanner);
                    break;
                case 3:
                    exit = true;
                    System.out.println("\nThank you for using Vehicle Rental System. Goodbye!");
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void handleRegister(Scanner scanner) {
        System.out.println("\n--- Renter Registration ---");
        System.out.print("Enter your Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter your Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter your Password: ");
        String password = scanner.nextLine().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("[ERROR] All fields are mandatory.");
            return;
        }

        authService.registerRenter(name, email, password);
    }

    private static void handleLogin(Scanner scanner) {
        System.out.println("\n--- User Login ---");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        if (authService.login(email, password)) {
            User user = authService.getCurrentUser();
            if ("ADMIN".equals(user.getRole())) {
                showAdminMenu(scanner);
            } else if ("RENTER".equals(user.getRole())) {
                showRenterMenu(scanner);
            }
        }
    }

    // --- Admin Operations ---

    private static void showAdminMenu(Scanner scanner) {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. View All Vehicles");
            System.out.println("2. Add Vehicle");
            System.out.println("3. Update Vehicle");
            System.out.println("4. Delete Vehicle");
            System.out.println("5. Update Vehicle Stock Count");
            System.out.println("6. Change Security Deposit");
            System.out.println("7. Service Vehicle");
            System.out.println("8. View Reports");
            System.out.println("9. Logout");
            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    viewAllVehiclesAdmin();
                    break;
                case 2:
                    handleAddVehicle(scanner);
                    break;
                case 3:
                    handleUpdateVehicle(scanner);
                    break;
                case 4:
                    handleDeleteVehicle(scanner);
                    break;
                case 5:
                    handleUpdateStockCount(scanner);
                    break;
                case 6:
                    handleChangeSecurityDeposit(scanner);
                    break;
                case 7:
                    handleServiceVehicle(scanner);
                    break;
                case 8:
                    showReportsMenu(scanner, true);
                    break;
                case 9:
                    authService.logout();
                    logout = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please try again.");
            }
        }
    }

    private static void viewAllVehiclesAdmin() {
        System.out.println("\n--- Fleet Inventory (Admin View) ---");
        List<Vehicle> list = rentalService.getAllVehiclesList(false);
        if (list.isEmpty()) {
            System.out.println("No vehicles in inventory.");
            return;
        }
        for (Vehicle v : list) {
            System.out.println(v);
        }
    }

    private static void handleAddVehicle(Scanner scanner) {
        System.out.println("\n--- Add Vehicle ---");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Type (CAR/BIKE): ");
        String type = scanner.nextLine().trim();
        System.out.print("Enter Number Plate (e.g. TN01AB1234): ");
        String plate = scanner.nextLine().trim();
        int count = readInt(scanner, "Enter Stock Quantity: ");
        double price = readDouble(scanner, "Enter Rental Price (per day): ");
        double deposit = readDouble(scanner, "Enter Required Security Deposit: ");

        if (name.isEmpty() || type.isEmpty() || plate.isEmpty()) {
            System.out.println("[ERROR] All fields are mandatory.");
            return;
        }

        rentalService.addVehicle(name, type, plate, count, price, deposit);
    }

    private static void handleUpdateVehicle(Scanner scanner) {
        System.out.println("\n--- Update Vehicle Details ---");
        System.out.print("Enter Vehicle ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter New Name: ");
        String name = scanner.nextLine().trim();
        double price = readDouble(scanner, "Enter New Rental Price (per day): ");
        double deposit = readDouble(scanner, "Enter New Security Deposit: ");

        if (id.isEmpty() || name.isEmpty()) {
            System.out.println("[ERROR] Fields cannot be empty.");
            return;
        }

        rentalService.updateVehicle(id, name, price, deposit);
    }

    private static void handleDeleteVehicle(Scanner scanner) {
        System.out.println("\n--- Delete Vehicle ---");
        System.out.print("Enter Vehicle ID to delete: ");
        String id = scanner.nextLine().trim();
        rentalService.deleteVehicle(id);
    }

    private static void handleUpdateStockCount(Scanner scanner) {
        System.out.println("\n--- Update Vehicle Stock Count ---");
        System.out.print("Enter Vehicle ID: ");
        String id = scanner.nextLine().trim();
        int count = readInt(scanner, "Enter New Total Stock Count: ");
        rentalService.updateVehicleCount(id, count);
    }

    private static void handleChangeSecurityDeposit(Scanner scanner) {
        System.out.println("\n--- Change Security Deposit ---");
        System.out.print("Enter Vehicle ID: ");
        String id = scanner.nextLine().trim();
        double deposit = readDouble(scanner, "Enter New Security Deposit: ");
        rentalService.changeSecurityDeposit(id, deposit);
    }

    private static void handleServiceVehicle(Scanner scanner) {
        System.out.println("\n--- Service Vehicle ---");
        System.out.print("Enter Vehicle ID to send for servicing: ");
        String id = scanner.nextLine().trim();
        rentalService.serviceVehicle(id);
    }

    // --- Renter Operations ---

    private static void showRenterMenu(Scanner scanner) {
        boolean logout = false;
        Renter renter = (Renter) authService.getCurrentUser();
        while (!logout) {
            System.out.println("\n=== RENTER DASHBOARD ===");
            System.out.println("Welcome, " + renter.getName() + " | Account Deposit: ₹" + renter.getSecurityDeposit());
            System.out.println("1. Browse & Search Vehicles");
            System.out.println("2. Add Vehicle to Cart");
            System.out.println("3. View Cart & Checkout");
            System.out.println("4. Return Rented Vehicle");
            System.out.println("5. Exchange Rented Vehicle");
            System.out.println("6. Extend Rental Duration");
            System.out.println("7. View My Profile & History");
            System.out.println("8. Deposit Account Top-up");
            System.out.println("9. View Reports Dashboard");
            System.out.println("10. Logout");
            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    browseVehiclesRenter(scanner);
                    break;
                case 2:
                    handleAddToCart(scanner, renter);
                    break;
                case 3:
                    handleCartCheckout(scanner, renter);
                    break;
                case 4:
                    handleReturnVehicle(scanner, renter);
                    break;
                case 5:
                    handleExchangeVehicle(scanner, renter);
                    break;
                case 6:
                    handleExtendRental(scanner, renter);
                    break;
                case 7:
                    viewRenterProfile(renter);
                    break;
                case 8:
                    handleDepositTopup(scanner, renter);
                    break;
                case 9:
                    showReportsMenu(scanner, false);
                    break;
                case 10:
                    authService.logout();
                    logout = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please try again.");
            }
        }
    }

    private static void browseVehiclesRenter(Scanner scanner) {
        System.out.println("\n--- Search & View Catalog ---");
        System.out.println("1. View All Available Vehicles (Excludes Due for Service & Out of Stock)");
        System.out.println("2. Search by Name");
        System.out.println("3. Search by Number Plate");
        System.out.println("4. Sort Catalog by Name");
        System.out.println("5. Sort Catalog by Available Stock");
        int sub = readInt(scanner, "Enter choice: ");

        List<Vehicle> list;
        switch (sub) {
            case 1:
                list = rentalService.getAllVehiclesList(true);
                displayVehicleListForRenter(list);
                break;
            case 2:
                System.out.print("Enter partial name: ");
                String name = scanner.nextLine().trim();
                list = rentalService.searchByName(name, true);
                displayVehicleListForRenter(list);
                break;
            case 3:
                System.out.print("Enter plate number: ");
                String plate = scanner.nextLine().trim();
                Vehicle v = rentalService.searchByNumberPlate(plate, true);
                if (v != null && v.getAvailableCount() > 0) {
                    System.out.println(v);
                } else {
                    System.out.println("No matching available vehicle found.");
                }
                break;
            case 4:
                list = rentalService.getVehiclesSortedByName(true);
                displayVehicleListForRenter(list);
                break;
            case 5:
                list = rentalService.getVehiclesSortedByAvailableCount(true);
                displayVehicleListForRenter(list);
                break;
            default:
                System.out.println("[ERROR] Invalid choice.");
        }
    }

    private static void displayVehicleListForRenter(List<Vehicle> list) {
        if (list.isEmpty()) {
            System.out.println("No matching vehicles available at this time.");
            return;
        }
        for (Vehicle v : list) {
            if (v.getAvailableCount() > 0) {
                System.out.println(v);
            }
        }
    }

    private static void handleAddToCart(Scanner scanner, Renter renter) {
        System.out.print("Enter Vehicle ID to add to cart: ");
        String id = scanner.nextLine().trim();
        rentalService.addVehicleToCart(renter, id);
    }

    private static void handleCartCheckout(Scanner scanner, Renter renter) {
        System.out.println("\n--- My Cart ---");
        List<Vehicle> cart = renter.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        for (Vehicle v : cart) {
            System.out.println("- " + v.getName() + " (ID: " + v.getId() + ") | Type: " + v.getType() + " | Price: ₹" + v.getRentalPrice() + "/day");
        }

        System.out.println("\n1. Proceed to Checkout");
        System.out.println("2. Remove Vehicle from Cart");
        System.out.println("3. Back");
        int choice = readInt(scanner, "Choose action: ");

        if (choice == 1) {
            int days = readInt(scanner, "Enter rental duration (in days): ");
            rentalService.checkout(renter, days);
        } else if (choice == 2) {
            System.out.print("Enter Vehicle ID to remove: ");
            String id = scanner.nextLine().trim();
            rentalService.removeVehicleFromCart(renter, id);
        }
    }

    private static void handleReturnVehicle(Scanner scanner, Renter renter) {
        System.out.println("\n--- Return Vehicle ---");
        List<Renter.ActiveRental> active = renter.getActiveRentals();
        if (active.isEmpty()) {
            System.out.println("You have no active rentals.");
            return;
        }

        System.out.println("Active rentals:");
        for (Renter.ActiveRental ar : active) {
            System.out.println("- ID: " + ar.getVehicle().getId() + " | " + ar);
        }

        System.out.print("Enter Vehicle ID to return: ");
        String id = scanner.nextLine().trim();

        // Find the matching rental to display current KM details
        Renter.ActiveRental target = null;
        for (Renter.ActiveRental ar : active) {
            if (ar.getVehicle().getId().equalsIgnoreCase(id)) {
                target = ar;
                break;
            }
        }
        if (target == null) {
            System.out.println("[ERROR] Vehicle ID not matching any active rental.");
            return;
        }

        System.out.println("[INFO] Odometer reading at start of rental was: " + target.getStartKm() + " KM");
        double returnKm = readDouble(scanner, "Enter Current Odometer Reading: ");
        
        System.out.println("Specify Damage Level (NONE, LOW, MEDIUM, HIGH, LOST):");
        String damage = scanner.nextLine().trim().toUpperCase();

        System.out.println("Select Payment Mode:");
        System.out.println("1. Cash");
        System.out.println("2. Deduct from Security Deposit Account");
        int payChoice = readInt(scanner, "Enter choice: ");
        String payMode = (payChoice == 2) ? "DEPOSIT" : "CASH";

        rentalService.returnVehicle(renter, id, returnKm, damage, payMode);
    }

    private static void handleExchangeVehicle(Scanner scanner, Renter renter) {
        System.out.println("\n--- Exchange Vehicle ---");
        List<Renter.ActiveRental> active = renter.getActiveRentals();
        if (active.isEmpty()) {
            System.out.println("You have no active rentals.");
            return;
        }

        System.out.println("Active rentals:");
        for (Renter.ActiveRental ar : active) {
            System.out.println("- ID: " + ar.getVehicle().getId() + " | " + ar);
        }

        System.out.print("Enter Active Vehicle ID you wish to return: ");
        String oldId = scanner.nextLine().trim();

        // Check if renter actually has this rental
        Renter.ActiveRental oldRental = null;
        for (Renter.ActiveRental ar : active) {
            if (ar.getVehicle().getId().equalsIgnoreCase(oldId)) {
                oldRental = ar;
                break;
            }
        }
        if (oldRental == null) {
            System.out.println("[ERROR] Vehicle not found in active rentals.");
            return;
        }

        String type = oldRental.getVehicle().getType();
        System.out.println("\nAvailable exchange options (of type " + type + "):");
        List<Vehicle> availables = rentalService.filterVehiclesByType(type, true);
        boolean anyOption = false;
        for (Vehicle v : availables) {
            if (v.getAvailableCount() > 0 && !v.getId().equalsIgnoreCase(oldId)) {
                System.out.println(v);
                anyOption = true;
            }
        }

        if (!anyOption) {
            System.out.println("No other available " + type + "s in stock for exchange.");
            return;
        }

        System.out.print("Enter New Vehicle ID you want to rent: ");
        String newId = scanner.nextLine().trim();
        Vehicle newVehicle = rentalService.getVehicleMap().get(newId);
        if (newVehicle == null || !newVehicle.getType().equalsIgnoreCase(type) || newVehicle.getAvailableCount() <= 0) {
            System.out.println("[ERROR] Invalid vehicle choice. Exchange cancelled.");
            return;
        }

        System.out.println("\n--- Return Current Vehicle Odometer Details ---");
        System.out.println("[INFO] Start Odometer of current vehicle: " + oldRental.getStartKm() + " KM");
        double returnKm = readDouble(scanner, "Enter Current Odometer Reading of " + oldRental.getVehicle().getName() + ": ");

        System.out.print("Specify Damage Level for returned vehicle (NONE, LOW, MEDIUM, HIGH, LOST): ");
        String damage = scanner.nextLine().trim().toUpperCase();

        System.out.println("Select Payment Mode for returned vehicle's charges:");
        System.out.println("1. Cash");
        System.out.println("2. Deduct from Deposit");
        int payChoice = readInt(scanner, "Enter choice: ");
        String payMode = (payChoice == 2) ? "DEPOSIT" : "CASH";

        int newDays = readInt(scanner, "Enter rental duration for the exchange vehicle (in days): ");

        rentalService.exchangeVehicle(renter, oldId, newId, returnKm, damage, payMode, newDays);
    }

    private static void handleExtendRental(Scanner scanner, Renter renter) {
        System.out.println("\n--- Extend Rental ---");
        List<Renter.ActiveRental> active = renter.getActiveRentals();
        if (active.isEmpty()) {
            System.out.println("You have no active rentals.");
            return;
        }

        System.out.println("Active rentals:");
        for (Renter.ActiveRental ar : active) {
            System.out.println("- ID: " + ar.getVehicle().getId() + " | " + ar);
        }

        System.out.print("Enter Vehicle ID to extend: ");
        String id = scanner.nextLine().trim();
        int days = readInt(scanner, "Enter number of extra days: ");

        rentalService.extendRental(renter, id, days);
    }

    private static void viewRenterProfile(Renter renter) {
        System.out.println("\n====================================");
        System.out.println("       RENTER PROFILE DETAILS       ");
        System.out.println("====================================");
        System.out.println("Renter ID:       " + renter.getId());
        System.out.println("Name:            " + renter.getName());
        System.out.println("Email:           " + renter.getEmail());
        System.out.println("Deposit Balance: ₹" + renter.getSecurityDeposit());
        
        System.out.println("\n--- Active Rentals (" + renter.getActiveRentals().size() + ") ---");
        if (renter.getActiveRentals().isEmpty()) {
            System.out.println("No active rentals.");
        } else {
            for (Renter.ActiveRental ar : renter.getActiveRentals()) {
                System.out.println("- " + ar);
            }
        }

        System.out.println("\n--- My Rental History Logs ---");
        if (renter.getRentalLogs().isEmpty()) {
            System.out.println("No history recorded yet.");
        } else {
            for (String log : renter.getRentalLogs()) {
                System.out.println(log);
            }
        }
        System.out.println("====================================\n");
    }

    private static void handleDepositTopup(Scanner scanner, Renter renter) {
        System.out.println("\n--- Deposit Top-up ---");
        System.out.println("Current Balance: ₹" + renter.getSecurityDeposit());
        double amt = readDouble(scanner, "Enter amount to top up (₹): ");
        if (amt <= 0) {
            System.out.println("[ERROR] Top-up amount must be greater than zero.");
            return;
        }
        renter.addDeposit(amt);
        System.out.println("[SUCCESS] Top-up complete. New balance: ₹" + renter.getSecurityDeposit());
    }

    // --- Reports Dashboard Menu ---

    private static void showReportsMenu(Scanner scanner, boolean isAdmin) {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== REPORTS & LISTING SERVICES ===");
            System.out.println("1. View Vehicles Due for Service");
            System.out.println("2. Sort Vehicles by Rental Price (Low to High)");
            System.out.println("3. Search Vehicle (Name/Number Plate)");
            System.out.println("4. Filter Vehicles (Car / Bike)");
            System.out.println("5. List Never Rented Vehicles");
            System.out.println("6. List Currently Rented Vehicles (Global Active Rentals)");
            System.out.println("7. Overall Rental History logs");
            System.out.println("8. Back to previous dashboard");

            int choice = readInt(scanner, "Enter your choice: ");
            boolean renterRestriction = !isAdmin; // Renter will filter out service-due and out-of-stock from general searches

            switch (choice) {
                case 1:
                    reportDueForService();
                    break;
                case 2:
                    reportSortedByPrice(renterRestriction);
                    break;
                case 3:
                    reportSearchVehicle(scanner, renterRestriction);
                    break;
                case 4:
                    reportFilterByType(scanner, renterRestriction);
                    break;
                case 5:
                    reportNeverRented();
                    break;
                case 6:
                    reportCurrentlyRentedGlobal();
                    break;
                case 7:
                    reportOverallRentalHistory();
                    break;
                case 8:
                    back = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please try again.");
            }
        }
    }

    private static void reportDueForService() {
        System.out.println("\n--- REPORT: Vehicles Due for Service ---");
        List<Vehicle> list = rentalService.getDueForServiceVehicles();
        if (list.isEmpty()) {
            System.out.println("No vehicles are currently due for service.");
            return;
        }
        for (Vehicle v : list) {
            System.out.println(v.getName() + " (" + v.getNumberPlate() + ") | ID: " + v.getId() + 
                               " | Current KM: " + v.getKilometersRun() + " | KM since last service: " + 
                               (v.getKilometersRun() - v.getLastServiceKm()));
        }
    }

    private static void reportSortedByPrice(boolean excludeDue) {
        System.out.println("\n--- REPORT: Vehicles Sorted by Price (Low to High) ---");
        List<Vehicle> list = rentalService.getVehiclesSortedByPrice(excludeDue);
        displayReportList(list);
    }

    private static void reportSearchVehicle(Scanner scanner, boolean excludeDue) {
        System.out.println("\n--- REPORT: Search Vehicle ---");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by Number Plate");
        int choice = readInt(scanner, "Choose: ");

        if (choice == 1) {
            System.out.print("Enter name query: ");
            String q = scanner.nextLine().trim();
            List<Vehicle> results = rentalService.searchByName(q, excludeDue);
            displayReportList(results);
        } else if (choice == 2) {
            System.out.print("Enter number plate query: ");
            String q = scanner.nextLine().trim();
            Vehicle v = rentalService.searchByNumberPlate(q, excludeDue);
            if (v != null) {
                System.out.println(v);
            } else {
                System.out.println("No matching vehicle found.");
            }
        } else {
            System.out.println("[ERROR] Invalid choice.");
        }
    }

    private static void reportFilterByType(Scanner scanner, boolean excludeDue) {
        System.out.print("Enter type to filter (CAR/BIKE): ");
        String type = scanner.nextLine().trim();
        List<Vehicle> list = rentalService.filterVehiclesByType(type, excludeDue);
        displayReportList(list);
    }

    private static void reportNeverRented() {
        System.out.println("\n--- REPORT: Never Rented Vehicles ---");
        List<Vehicle> list = rentalService.getNeverRentedVehicles();
        if (list.isEmpty()) {
            System.out.println("Every vehicle in inventory has been rented at least once.");
            return;
        }
        for (Vehicle v : list) {
            System.out.println(v);
        }
    }

    private static void reportCurrentlyRentedGlobal() {
        System.out.println("\n--- REPORT: Global Currently Rented Vehicles ---");
        List<String> list = rentalService.getCurrentlyRentedVehicles(authService.getAllUsers());
        if (list.isEmpty()) {
            System.out.println("No vehicles are currently rented by any renter.");
            return;
        }
        for (String s : list) {
            System.out.println(s);
        }
    }

    private static void reportOverallRentalHistory() {
        System.out.println("\n--- REPORT: Overall Rental Transaction History Logs ---");
        List<String> list = rentalService.getOverallRentalHistory();
        if (list.isEmpty()) {
            System.out.println("No rental operations have been logged yet.");
            return;
        }
        for (String log : list) {
            System.out.println(log);
        }
    }

    private static void displayReportList(List<Vehicle> list) {
        if (list.isEmpty()) {
            System.out.println("No vehicles matching description.");
            return;
        }
        for (Vehicle v : list) {
            System.out.println(v);
        }
    }

    // --- Safe Console Read Helpers ---

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid decimal number.");
            }
        }
    }
}
