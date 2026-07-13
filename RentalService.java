import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RentalService {
    private Map<String, Vehicle> vehicleMap;
    private List<String> overallRentalHistory;
    private int vehicleCountSeq;

    public RentalService() {
        this.vehicleMap = new HashMap<>();
        this.overallRentalHistory = new ArrayList<>();
        this.vehicleCountSeq = 0;
        seedInitialVehicles();
    }

    private void seedInitialVehicles() {
        addVehicle("Maruti Swift", "CAR", "TN01AB1234", 3, 1200.0, 10000.0);
        addVehicle("Honda City", "CAR", "TN02CD5678", 2, 2000.0, 15000.0);
        addVehicle("RE Classic 350", "BIKE", "TN03EF9012", 4, 800.0, 4000.0);
        addVehicle("Honda Activa", "BIKE", "TN04GH3456", 5, 450.0, 3000.0);
    }

    // --- Admin Vehicle Management ---

    public boolean addVehicle(String name, String type, String numberPlate, int totalCount, double rentalPrice, double securityDeposit) {
        if (!"CAR".equalsIgnoreCase(type) && !"BIKE".equalsIgnoreCase(type)) {
            System.out.println("[ERROR] Vehicle type must be CAR or BIKE.");
            return false;
        }
        if (!ValidationUtil.isValidNumberPlate(numberPlate)) {
            System.out.println("[ERROR] Invalid number plate format.");
            return false;
        }
        for (Vehicle v : vehicleMap.values()) {
            if (v.getNumberPlate().equalsIgnoreCase(numberPlate)) {
                System.out.println("[ERROR] A vehicle with this number plate already exists.");
                return false;
            }
        }

        // Validate Minimum Security Deposits
        if ("CAR".equalsIgnoreCase(type) && securityDeposit < 10000.0) {
            System.out.println("[ERROR] Minimum security deposit for CAR is ₹10,000.");
            return false;
        }
        if ("BIKE".equalsIgnoreCase(type) && securityDeposit < 3000.0) {
            System.out.println("[ERROR] Minimum security deposit for BIKE is ₹3,000.");
            return false;
        }

        vehicleCountSeq++;
        String id = "V" + String.format("%03d", vehicleCountSeq);
        Vehicle vehicle = new Vehicle(id, name, type, numberPlate, totalCount, rentalPrice, securityDeposit);
        vehicleMap.put(id, vehicle);
        System.out.println("[SUCCESS] Vehicle added: " + name + " (ID: " + id + ")");
        return true;
    }

    public boolean updateVehicle(String vehicleId, String name, double rentalPrice, double securityDeposit) {
        Vehicle vehicle = vehicleMap.get(vehicleId);
        if (vehicle == null) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }

        // Validate Minimum Security Deposits
        if ("CAR".equalsIgnoreCase(vehicle.getType()) && securityDeposit < 10000.0) {
            System.out.println("[ERROR] Minimum security deposit for CAR is ₹10,000.");
            return false;
        }
        if ("BIKE".equalsIgnoreCase(vehicle.getType()) && securityDeposit < 3000.0) {
            System.out.println("[ERROR] Minimum security deposit for BIKE is ₹3,000.");
            return false;
        }

        vehicle.setName(name);
        vehicle.setRentalPrice(rentalPrice);
        vehicle.setSecurityDeposit(securityDeposit);
        System.out.println("[SUCCESS] Vehicle details updated successfully.");
        return true;
    }

    public boolean deleteVehicle(String vehicleId) {
        if (!vehicleMap.containsKey(vehicleId)) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }
        vehicleMap.remove(vehicleId);
        System.out.println("[SUCCESS] Vehicle deleted successfully.");
        return true;
    }

    public boolean updateVehicleCount(String vehicleId, int newTotalCount) {
        Vehicle vehicle = vehicleMap.get(vehicleId);
        if (vehicle == null) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }
        if (newTotalCount < 0) {
            System.out.println("[ERROR] Total count cannot be negative.");
            return false;
        }

        int currentlyRented = vehicle.getTotalCount() - vehicle.getAvailableCount();
        if (newTotalCount < currentlyRented) {
            System.out.println("[ERROR] Cannot reduce total count below currently rented count (" + currentlyRented + ").");
            return false;
        }

        vehicle.setTotalCount(newTotalCount);
        vehicle.setAvailableCount(newTotalCount - currentlyRented);
        System.out.println("[SUCCESS] Vehicle count updated. Total: " + vehicle.getTotalCount() + ", Available: " + vehicle.getAvailableCount());
        return true;
    }

    public boolean changeSecurityDeposit(String vehicleId, double newDeposit) {
        Vehicle vehicle = vehicleMap.get(vehicleId);
        if (vehicle == null) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }

        if ("CAR".equalsIgnoreCase(vehicle.getType()) && newDeposit < 10000.0) {
            System.out.println("[ERROR] Minimum security deposit for CAR is ₹10,000.");
            return false;
        }
        if ("BIKE".equalsIgnoreCase(vehicle.getType()) && newDeposit < 3000.0) {
            System.out.println("[ERROR] Minimum security deposit for BIKE is ₹3,000.");
            return false;
        }

        vehicle.setSecurityDeposit(newDeposit);
        System.out.println("[SUCCESS] Security deposit changed to ₹" + newDeposit);
        return true;
    }

    public boolean serviceVehicle(String vehicleId) {
        Vehicle vehicle = vehicleMap.get(vehicleId);
        if (vehicle == null) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }
        if (!vehicle.isDueForService()) {
            System.out.println("[NOTE] Vehicle does not require service at this moment.");
        }
        vehicle.setLastServiceKm(vehicle.getKilometersRun());
        System.out.println("[SUCCESS] Vehicle " + vehicle.getName() + " (" + vehicle.getNumberPlate() + ") serviced successfully. Maintenance odometer reset.");
        return true;
    }

    // --- Search & Listing Methods ---

    public Map<String, Vehicle> getVehicleMap() {
        return vehicleMap;
    }

    public List<Vehicle> getAllVehiclesList(boolean excludeServiceDue) {
        List<Vehicle> list = new ArrayList<>();
        for (Vehicle v : vehicleMap.values()) {
            if (excludeServiceDue && v.isDueForService()) {
                continue;
            }
            list.add(v);
        }
        return list;
    }

    public List<Vehicle> searchByName(String name, boolean excludeServiceDue) {
        List<Vehicle> results = new ArrayList<>();
        for (Vehicle v : vehicleMap.values()) {
            if (excludeServiceDue && v.isDueForService()) {
                continue;
            }
            if (v.getName().toLowerCase().contains(name.toLowerCase())) {
                results.add(v);
            }
        }
        return results;
    }

    public Vehicle searchByNumberPlate(String plate, boolean excludeServiceDue) {
        for (Vehicle v : vehicleMap.values()) {
            if (excludeServiceDue && v.isDueForService()) {
                continue;
            }
            if (v.getNumberPlate().equalsIgnoreCase(plate)) {
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> getVehiclesSortedByName(boolean excludeServiceDue) {
        List<Vehicle> list = getAllVehiclesList(excludeServiceDue);
        list.sort(Comparator.comparing(Vehicle::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<Vehicle> getVehiclesSortedByAvailableCount(boolean excludeServiceDue) {
        List<Vehicle> list = getAllVehiclesList(excludeServiceDue);
        list.sort(Comparator.comparingInt(Vehicle::getAvailableCount).reversed());
        return list;
    }

    public List<Vehicle> getVehiclesSortedByPrice(boolean excludeServiceDue) {
        List<Vehicle> list = getAllVehiclesList(excludeServiceDue);
        list.sort(Comparator.comparingDouble(Vehicle::getRentalPrice));
        return list;
    }

    public List<Vehicle> filterVehiclesByType(String type, boolean excludeServiceDue) {
        List<Vehicle> results = new ArrayList<>();
        for (Vehicle v : vehicleMap.values()) {
            if (excludeServiceDue && v.isDueForService()) {
                continue;
            }
            if (v.getType().equalsIgnoreCase(type)) {
                results.add(v);
            }
        }
        return results;
    }

    // --- Rental Core Operations ---

    public boolean addVehicleToCart(Renter renter, String vehicleId) {
        Vehicle vehicle = vehicleMap.get(vehicleId);
        if (vehicle == null) {
            System.out.println("[ERROR] Vehicle not found.");
            return false;
        }
        if (vehicle.isDueForService()) {
            System.out.println("[ERROR] Vehicle is due for service and cannot be rented.");
            return false;
        }
        if (vehicle.getAvailableCount() <= 0) {
            System.out.println("[ERROR] Vehicle is currently out of stock.");
            return false;
        }
        if (renter.getCart().contains(vehicle)) {
            System.out.println("[ERROR] Vehicle is already in your cart.");
            return false;
        }

        // Cannot Rent Same Vehicle Again rule
        if (renter.getRentedVehicleIdsHistory().contains(vehicleId)) {
            System.out.println("[ERROR] You have rented this vehicle before. Same vehicle cannot be rented again.");
            return false;
        }

        // Max 1 Car and 1 Bike rule (checking active rentals + cart)
        int carCount = 0;
        int bikeCount = 0;

        for (Renter.ActiveRental r : renter.getActiveRentals()) {
            if ("CAR".equalsIgnoreCase(r.getVehicle().getType())) carCount++;
            if ("BIKE".equalsIgnoreCase(r.getVehicle().getType())) bikeCount++;
        }
        for (Vehicle v : renter.getCart()) {
            if ("CAR".equalsIgnoreCase(v.getType())) carCount++;
            if ("BIKE".equalsIgnoreCase(v.getType())) bikeCount++;
        }

        if ("CAR".equalsIgnoreCase(vehicle.getType()) && carCount >= 1) {
            System.out.println("[ERROR] Maximum rental limit of 1 CAR reached.");
            return false;
        }
        if ("BIKE".equalsIgnoreCase(vehicle.getType()) && bikeCount >= 1) {
            System.out.println("[ERROR] Maximum rental limit of 1 BIKE reached.");
            return false;
        }

        // Deposit Check
        double totalRequiredDeposit = vehicle.getSecurityDeposit();
        for (Renter.ActiveRental ar : renter.getActiveRentals()) {
            totalRequiredDeposit += ar.getVehicle().getSecurityDeposit();
        }
        for (Vehicle v : renter.getCart()) {
            totalRequiredDeposit += v.getSecurityDeposit();
        }

        if (renter.getSecurityDeposit() < totalRequiredDeposit) {
            System.out.println("[ERROR] Insufficient security deposit. Required held deposit: ₹" + totalRequiredDeposit + 
                               ", Your current deposit: ₹" + renter.getSecurityDeposit());
            return false;
        }

        renter.getCart().add(vehicle);
        System.out.println("[SUCCESS] Added " + vehicle.getName() + " to cart.");
        return true;
    }

    public boolean removeVehicleFromCart(Renter renter, String vehicleId) {
        Vehicle target = null;
        for (Vehicle v : renter.getCart()) {
            if (v.getId().equalsIgnoreCase(vehicleId)) {
                target = v;
                break;
            }
        }
        if (target == null) {
            System.out.println("[ERROR] Vehicle not found in your cart.");
            return false;
        }
        renter.getCart().remove(target);
        System.out.println("[SUCCESS] Removed " + target.getName() + " from cart.");
        return true;
    }

    public boolean checkout(Renter renter, int durationDays) {
        if (renter.getCart().isEmpty()) {
            System.out.println("[ERROR] Your cart is empty.");
            return false;
        }
        if (durationDays <= 0) {
            System.out.println("[ERROR] Rental duration must be at least 1 day.");
            return false;
        }

        // Final verification of available counts
        for (Vehicle v : renter.getCart()) {
            if (v.getAvailableCount() <= 0) {
                System.out.println("[ERROR] Vehicle " + v.getName() + " became unavailable.");
                return false;
            }
            if (v.isDueForService()) {
                System.out.println("[ERROR] Vehicle " + v.getName() + " is due for service.");
                return false;
            }
        }

        LocalDate today = LocalDate.now();
        System.out.println("\n--- Checkout Receipt ---");
        for (Vehicle v : renter.getCart()) {
            v.setAvailableCount(v.getAvailableCount() - 1);
            v.incrementTimesRented();
            Renter.ActiveRental rental = new Renter.ActiveRental(v, today, durationDays, v.getKilometersRun());
            renter.getActiveRentals().add(rental);
            System.out.println("Rented: " + v.getName() + " (" + v.getNumberPlate() + ") for " + durationDays + " days.");
        }
        renter.getCart().clear();
        System.out.println("[SUCCESS] Checkout completed successfully.");
        return true;
    }

    public boolean returnVehicle(Renter renter, String vehicleId, double currentKm, String damageLevel, String paymentMethod) {
        Renter.ActiveRental targetRental = null;
        for (Renter.ActiveRental ar : renter.getActiveRentals()) {
            if (ar.getVehicle().getId().equalsIgnoreCase(vehicleId)) {
                targetRental = ar;
                break;
            }
        }

        if (targetRental == null) {
            System.out.println("[ERROR] Active rental for vehicle ID " + vehicleId + " not found.");
            return false;
        }

        Vehicle vehicle = targetRental.getVehicle();
        if (currentKm < targetRental.getStartKm()) {
            System.out.println("[ERROR] Return KM (" + currentKm + ") cannot be less than start KM (" + targetRental.getStartKm() + ").");
            return false;
        }

        // Calculate days elapsed
        LocalDate today = LocalDate.now();
        long days = ChronoUnit.DAYS.between(targetRental.getRentDate(), today);
        if (days <= 0) {
            days = 1; // Same Day Return charges 1 day
        }

        double kmRunThisTrip = currentKm - targetRental.getStartKm();

        // Calculate base charge
        double baseCharge = days * vehicle.getRentalPrice();
        if (kmRunThisTrip > 500) {
            baseCharge *= 1.15; // 15% Extra Charge if KM > 500
        }

        // Calculate Damage Fine
        double damageFine = 0;
        double damagePercent = 0;
        String level = damageLevel.toUpperCase();
        switch (level) {
            case "LOW":
                damagePercent = 0.20;
                break;
            case "MEDIUM":
                damagePercent = 0.50;
                break;
            case "HIGH":
                damagePercent = 0.75;
                break;
            case "LOST":
                damagePercent = 1.00;
                break;
            case "NONE":
            default:
                damagePercent = 0.0;
                break;
        }
        damageFine = vehicle.getSecurityDeposit() * damagePercent;

        double totalBill = baseCharge + damageFine;

        // Process payment
        if ("DEPOSIT".equalsIgnoreCase(paymentMethod)) {
            renter.deductDeposit(totalBill);
            System.out.println("[INFO] Deducted ₹" + totalBill + " from deposit account.");
        } else {
            System.out.println("[INFO] Paid ₹" + totalBill + " in cash.");
        }

        // Update Vehicle Stats
        vehicle.addKilometers(kmRunThisTrip);
        if ("LOST".equalsIgnoreCase(level)) {
            // Decrement total capacity by 1 as the vehicle is lost permanently
            vehicle.setTotalCount(vehicle.getTotalCount() - 1);
            System.out.println("[WARNING] Vehicle marked as LOST. System stock updated.");
        } else {
            // Return to inventory
            vehicle.setAvailableCount(vehicle.getAvailableCount() + 1);
        }

        // Record history
        renter.addToHistory(vehicle.getId());
        String logEntry = "Returned: " + vehicle.getName() + " | Plate: " + vehicle.getNumberPlate() + 
                " | Days: " + days + " | Trip KM: " + kmRunThisTrip + " | Damage: " + level + 
                " | Base Charge: ₹" + baseCharge + " | Fine: ₹" + damageFine + " | Paid: ₹" + totalBill + " via " + paymentMethod;
        renter.addRentalLog(logEntry);
        overallRentalHistory.add("Renter ID: " + renter.getId() + " (" + renter.getName() + ") | " + logEntry);

        // Remove from active rentals
        renter.getActiveRentals().remove(targetRental);

        System.out.println("\n======= BILL RECEIPT =======");
        System.out.println("Renter: " + renter.getName() + " (" + renter.getId() + ")");
        System.out.println("Vehicle: " + vehicle.getName() + " [" + vehicle.getNumberPlate() + "]");
        System.out.println("Base Rental Days: " + days);
        System.out.println("Kilometers Run this trip: " + kmRunThisTrip + " KM");
        System.out.println("Damage Level: " + level + " (Fine: ₹" + damageFine + ")");
        System.out.println("Base Rental Charge: ₹" + baseCharge);
        System.out.println("Total Amount Due: ₹" + totalBill);
        System.out.println("Payment Mode: " + paymentMethod.toUpperCase());
        System.out.println("Renter Deposit Balance: ₹" + renter.getSecurityDeposit());
        System.out.println("============================\n");

        if (vehicle.isDueForService()) {
            System.out.println("[ALERT] Vehicle " + vehicle.getName() + " requires service immediately! It won't be listed for future rentals.");
        }

        return true;
    }

    public boolean exchangeVehicle(Renter renter, String oldVehicleId, String newVehicleId, double currentKm, String damageLevel, String paymentMethod, int newDurationDays) {
        // Step 1: Return the current vehicle
        System.out.println("[INFO] Processing return of current vehicle first...");
        boolean returnSuccess = returnVehicle(renter, oldVehicleId, currentKm, damageLevel, paymentMethod);
        if (!returnSuccess) {
            System.out.println("[ERROR] Exchange failed due to return failure.");
            return false;
        }

        // Step 2: Rent the new vehicle
        System.out.println("[INFO] Processing rental of exchange vehicle " + newVehicleId + "...");
        boolean cartSuccess = addVehicleToCart(renter, newVehicleId);
        if (!cartSuccess) {
            System.out.println("[ERROR] Exchange rental request failed. Cart could not be prepared.");
            return false;
        }

        boolean checkoutSuccess = checkout(renter, newDurationDays);
        if (!checkoutSuccess) {
            System.out.println("[ERROR] Exchange rental checkout failed.");
            renter.getCart().clear(); // cleanup cart
            return false;
        }

        System.out.println("[SUCCESS] Exchange process completed successfully.");
        return true;
    }

    public boolean extendRental(Renter renter, String vehicleId, int extraDays) {
        if (extraDays <= 0) {
            System.out.println("[ERROR] Extension days must be positive.");
            return false;
        }
        for (Renter.ActiveRental ar : renter.getActiveRentals()) {
            if (ar.getVehicle().getId().equalsIgnoreCase(vehicleId)) {
                ar.setDurationDays(ar.getDurationDays() + extraDays);
                System.out.println("[SUCCESS] Rental duration extended by " + extraDays + " days. New expected duration: " + ar.getDurationDays() + " days.");
                return true;
            }
        }
        System.out.println("[ERROR] Active rental for vehicle ID " + vehicleId + " not found.");
        return false;
    }

    // --- Reports ---

    public List<Vehicle> getDueForServiceVehicles() {
        List<Vehicle> list = new ArrayList<>();
        for (Vehicle v : vehicleMap.values()) {
            if (v.isDueForService()) {
                list.add(v);
            }
        }
        return list;
    }

    public List<Vehicle> getNeverRentedVehicles() {
        List<Vehicle> list = new ArrayList<>();
        for (Vehicle v : vehicleMap.values()) {
            if (v.getTimesRented() == 0) {
                list.add(v);
            }
        }
        return list;
    }

    public List<String> getCurrentlyRentedVehicles(Map<String, User> userMap) {
        List<String> list = new ArrayList<>();
        for (User u : userMap.values()) {
            if (u instanceof Renter) {
                Renter r = (Renter) u;
                for (Renter.ActiveRental ar : r.getActiveRentals()) {
                    list.add("Renter ID: " + r.getId() + " (" + r.getName() + ") | Vehicle: " + 
                             ar.getVehicle().getName() + " [" + ar.getVehicle().getNumberPlate() + "] | Rented on: " + 
                             ar.getRentDate() + " | Scheduled: " + ar.getDurationDays() + " days");
                }
            }
        }
        return list;
    }

    public List<String> getOverallRentalHistory() {
        return overallRentalHistory;
    }
}
