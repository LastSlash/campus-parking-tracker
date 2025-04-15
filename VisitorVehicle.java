public class VisitorVehicle extends Vehicle {
    private String phoneNumber;

    public VisitorVehicle(String plateNumber, String ownerName, double hoursParked, String phoneNumber) {
        super(plateNumber, ownerName, hoursParked);
        this.phoneNumber = phoneNumber;
    }

    public VisitorVehicle(String plateNumber, String ownerName, double hoursParked, int violationCount, String phoneNumber) {
        super(plateNumber, ownerName, hoursParked, violationCount);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public double calculateFee() {
        return getHoursParked() * 1.00;
    }

    public String toString() {
        return String.format("%-7s | %s | Phone: %s", "Visitor", super.toString(), phoneNumber);
    }
}
