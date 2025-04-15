public class FacultyCar extends Vehicle {
    private String department;

    public FacultyCar(String plateNumber, String ownerName, double hoursParked, String department) {
        super(plateNumber, ownerName, hoursParked);
        this.department = department;
    }

    public FacultyCar(String plateNumber, String ownerName, double hoursParked, int violationCount, String department) {
        super(plateNumber, ownerName, hoursParked, violationCount);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double calculateFee() {
        if (getHoursParked() <= 3.0) {
            return 0.0;
        }
        return (getHoursParked() - 3.0) * 0.50;
    }

    public String toString() {
        return String.format("%-7s | %s | Dept: %s", "Faculty", super.toString(), department);
    }
}
