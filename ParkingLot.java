import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class ParkingLot {
    public static final int CAPACITY = 15;
    public static final double VIOLATION_FINE = 5.00;
    private static final String FILE_NAME = "parking.csv";

    private ArrayList<Vehicle> vehicles;

    public ParkingLot() {
        vehicles = new ArrayList<Vehicle>();
    }

    public int getCapacity() {
        return CAPACITY;
    }

    public int getParkedCount() {
        return vehicles.size();
    }

    public int getRemainingSpots() {
        return CAPACITY - vehicles.size();
    }

    public Vehicle findVehicle(String plateNumber) {
        String target = plateNumber.trim();
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getPlateNumber().equalsIgnoreCase(target)) {
                return v;
            }
        }
        return null;
    }

    public void parkVehicle(Vehicle v) throws LotFullException {
        if (vehicles.size() >= CAPACITY) {
            throw new LotFullException("Parking lot is full! All " + CAPACITY + " spots are taken.");
        }
        vehicles.add(v);
    }

    public double checkoutVehicle(String plateNumber) {
        String target = plateNumber.trim();
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getPlateNumber().equalsIgnoreCase(target)) {
                vehicles.remove(i);
                return v.calculateFee() + (v.getViolationCount() * VIOLATION_FINE);
            }
        }
        return -1.0;
    }

    public boolean addViolation(String plateNumber) {
        Vehicle v = findVehicle(plateNumber);
        if (v != null) {
            v.addViolation();
            return true;
        }
        return false;
    }

    public String getAllVehiclesString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Parked Vehicles: " + vehicles.size() + " / " + CAPACITY
                + "   |   Remaining Spots: " + getRemainingSpots() + "\n");
        sb.append("------------------------------------------------------------------------------------------\n");
        if (vehicles.isEmpty()) {
            sb.append("No vehicles currently parked.\n");
        } else {
            for (int i = 0; i < vehicles.size(); i++) {
                sb.append((i + 1) + ". " + vehicles.get(i).toString() + "\n");
            }
        }
        return sb.toString();
    }

    public void saveToFile() {
        PrintWriter out = null;
        try {
            out = new PrintWriter(new FileWriter(FILE_NAME));
            out.println("type,plateNumber,ownerName,hoursParked,violationCount,extraInfo");
            for (int i = 0; i < vehicles.size(); i++) {
                Vehicle v = vehicles.get(i);
                String type = "";
                String extra = "";
                if (v instanceof StudentCar) {
                    type = "Student";
                    extra = ((StudentCar) v).getStudentId();
                } else if (v instanceof FacultyCar) {
                    type = "Faculty";
                    extra = ((FacultyCar) v).getDepartment();
                } else if (v instanceof VisitorVehicle) {
                    type = "Visitor";
                    extra = ((VisitorVehicle) v).getPhoneNumber();
                }
                // Replace commas so CSV columns stay aligned on reload
                String plate = v.getPlateNumber().replace(',', ' ');
                String owner = v.getOwnerName().replace(',', ' ');
                extra = extra.replace(',', ' ');
                out.println(type + "," + plate + "," + owner + ","
                        + v.getHoursParked() + "," + v.getViolationCount() + "," + extra);
            }
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    public void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        vehicles.clear();
        Scanner in = null;
        try {
            in = new Scanner(file);
            while (in.hasNextLine() && vehicles.size() < CAPACITY) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("type,")) {
                    continue;
                }
                String[] parts = splitCsvLine(line);
                if (parts == null) {
                    continue;
                }
                String type = parts[0].trim();
                String plate = parts[1].trim();
                String owner = parts[2].trim();
                double hours = Double.parseDouble(parts[3].trim());
                int violations = Integer.parseInt(parts[4].trim());
                String extra = parts[5].trim();

                if (type.equals("Student")) {
                    vehicles.add(new StudentCar(plate, owner, hours, violations, extra));
                } else if (type.equals("Faculty")) {
                    vehicles.add(new FacultyCar(plate, owner, hours, violations, extra));
                } else if (type.equals("Visitor")) {
                    vehicles.add(new VisitorVehicle(plate, owner, hours, violations, extra));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error reading saved numbers: " + e.getMessage());
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

    private String[] splitCsvLine(String line) {
        String[] parts = new String[6];
        int start = 0;
        for (int i = 0; i < 5; i++) {
            int commaIndex = line.indexOf(',', start);
            if (commaIndex == -1) {
                return null;
            }
            parts[i] = line.substring(start, commaIndex);
            start = commaIndex + 1;
        }
        parts[5] = line.substring(start);
        return parts;
    }
}
