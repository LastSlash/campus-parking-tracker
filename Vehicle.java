public abstract class Vehicle {
    private String plateNumber;
    private String ownerName;
    private double hoursParked;
    private int violationCount;

    public Vehicle(String plateNumber, String ownerName, double hoursParked) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.hoursParked = hoursParked;
        this.violationCount = 0;
    }

    public Vehicle(String plateNumber, String ownerName, double hoursParked, int violationCount) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.hoursParked = hoursParked;
        this.violationCount = violationCount;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public double getHoursParked() {
        return hoursParked;
    }

    public void setHoursParked(double hoursParked) {
        this.hoursParked = hoursParked;
    }

    public int getViolationCount() {
        return violationCount;
    }

    public void setViolationCount(int violationCount) {
        this.violationCount = violationCount;
    }

    public void addViolation() {
        violationCount++;
    }

    public abstract double calculateFee();

    public String toString() {
        return String.format("%-10s | %-15s | %5.1f hrs | Viol: %d | Fee: %5.2f JD",
                plateNumber, ownerName, hoursParked, violationCount, calculateFee());
    }
}
