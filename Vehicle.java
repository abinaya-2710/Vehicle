public class Vehicle {
    private String id;
    private String name;
    private String type; // CAR or BIKE
    private String numberPlate;
    private int totalCount;
    private int availableCount;
    private double rentalPrice; // Rental price per day
    private double securityDeposit; // Car min: ₹10000, Bike min: ₹3000
    private double kilometersRun;
    private double lastServiceKm;
    private int timesRented;

    public Vehicle(String id, String name, String type, String numberPlate, int totalCount, double rentalPrice, double securityDeposit) {
        this.id = id;
        this.name = name;
        this.type = type.toUpperCase();
        this.numberPlate = numberPlate;
        this.totalCount = totalCount;
        this.availableCount = totalCount;
        this.rentalPrice = rentalPrice;
        this.securityDeposit = securityDeposit;
        this.kilometersRun = 0.0;
        this.lastServiceKm = 0.0;
        this.timesRented = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type.toUpperCase();
    }

    public String getNumberPlate() {
        return numberPlate;
    }

    public void setNumberPlate(String numberPlate) {
        this.numberPlate = numberPlate;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getAvailableCount() {
        return availableCount;
    }

    public void setAvailableCount(int availableCount) {
        this.availableCount = availableCount;
    }

    public double getRentalPrice() {
        return rentalPrice;
    }

    public void setRentalPrice(double rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    public double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public double getKilometersRun() {
        return kilometersRun;
    }

    public void setKilometersRun(double kilometersRun) {
        this.kilometersRun = kilometersRun;
    }

    public double getLastServiceKm() {
        return lastServiceKm;
    }

    public void setLastServiceKm(double lastServiceKm) {
        this.lastServiceKm = lastServiceKm;
    }

    public int getTimesRented() {
        return timesRented;
    }

    public void incrementTimesRented() {
        this.timesRented++;
    }

    public void addKilometers(double km) {
        this.kilometersRun += km;
    }

    public boolean isDueForService() {
        double diff = kilometersRun - lastServiceKm;
        if ("CAR".equals(type)) {
            return diff >= 3000.0;
        } else if ("BIKE".equals(type)) {
            return diff >= 1500.0;
        }
        return false;
    }

    public double getKmUntilNextService() {
        double diff = kilometersRun - lastServiceKm;
        double interval = "CAR".equals(type) ? 3000.0 : 1500.0;
        return Math.max(0.0, interval - diff);
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", numberPlate='" + numberPlate + '\'' +
                ", count=" + availableCount + "/" + totalCount +
                ", price=₹" + rentalPrice + "/day" +
                ", deposit=₹" + securityDeposit +
                ", KM=" + kilometersRun +
                ", DueService=" + (isDueForService() ? "YES" : "NO") +
                '}';
    }
}
