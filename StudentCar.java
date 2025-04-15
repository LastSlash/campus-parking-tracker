public class StudentCar extends Vehicle {
    private String studentId;

    public StudentCar(String plateNumber, String ownerName, double hoursParked, String studentId) {
        super(plateNumber, ownerName, hoursParked);
        this.studentId = studentId;
    }

    public StudentCar(String plateNumber, String ownerName, double hoursParked, int violationCount, String studentId) {
        super(plateNumber, ownerName, hoursParked, violationCount);
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public double calculateFee() {
        double fee = getHoursParked() * 0.50;
        if (fee > 3.00) {
            return 3.00;
        }
        return fee;
    }

    public String toString() {
        return String.format("%-7s | %s | ID: %s", "Student", super.toString(), studentId);
    }
}
