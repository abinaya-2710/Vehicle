import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Renter extends User {
    private double securityDeposit;
    private List<Vehicle> cart;
    private List<ActiveRental> activeRentals;
    private Set<String> rentedVehicleIdsHistory;
    private List<String> rentalLogs;

    public Renter(String id, String name, String email, String password) {
        super(id, name, email, password, "RENTER");
        this.securityDeposit = 30000.0; // Initial deposit ₹30000
        this.cart = new ArrayList<>();
        this.activeRentals = new ArrayList<>();
        this.rentedVehicleIdsHistory = new HashSet<>();
        this.rentalLogs = new ArrayList<>();
    }

    public double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public void addDeposit(double amount) {
        this.securityDeposit += amount;
    }

    public void deductDeposit(double amount) {
        this.securityDeposit -= amount;
    }

    public List<Vehicle> getCart() {
        return cart;
    }

    public List<ActiveRental> getActiveRentals() {
        return activeRentals;
    }

    public Set<String> getRentedVehicleIdsHistory() {
        return rentedVehicleIdsHistory;
    }

    public void addToHistory(String vehicleId) {
        this.rentedVehicleIdsHistory.add(vehicleId);
    }

    public List<String> getRentalLogs() {
        return rentalLogs;
    }

    public void addRentalLog(String log) {
        this.rentalLogs.add(log);
    }

    // Helper to check if renter has an active rental of specific type (CAR or BIKE)
    public boolean hasActiveRentalOfType(String type) {
        for (ActiveRental rental : activeRentals) {
            if (rental.getVehicle().getType().equalsIgnoreCase(type)) {
                return true;
            }
        }
        return false;
    }

    // Static nested class to hold active rental details, keeping files count restricted as required
    public static class ActiveRental {
        private Vehicle vehicle;
        private LocalDate rentDate;
        private int durationDays;
        private double startKm;

        public ActiveRental(Vehicle vehicle, LocalDate rentDate, int durationDays, double startKm) {
            this.vehicle = vehicle;
            this.rentDate = rentDate;
            this.durationDays = durationDays;
            this.startKm = startKm;
        }

        public Vehicle getVehicle() {
            return vehicle;
        }

        public LocalDate getRentDate() {
            return rentDate;
        }

        public int getDurationDays() {
            return durationDays;
        }

        public void setDurationDays(int durationDays) {
            this.durationDays = durationDays;
        }

        public double getStartKm() {
            return startKm;
        }

        @Override
        public String toString() {
            return "Vehicle: " + vehicle.getName() + " (" + vehicle.getNumberPlate() + 
                   "), Rented on: " + rentDate + ", Expected Days: " + durationDays;
        }
    }

    @Override
    public String toString() {
        return "Renter{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", securityDeposit=₹" + securityDeposit +
                ", activeRentalsCount=" + activeRentals.size() +
                '}';
    }
}
