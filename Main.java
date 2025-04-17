import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class Main extends JFrame implements ActionListener {
    private ParkingLot parkingLot;

    private JComboBox<String> typeBox;
    private JTextField plateField;
    private JTextField ownerField;
    private JTextField hoursField;
    private JTextField extraField;
    private JLabel extraLabel;

    private JTextArea displayArea;

    private JButton parkButton;
    private JButton checkoutButton;
    private JButton violationButton;
    private JButton saveExitButton;

    public Main() {
        parkingLot = new ParkingLot();
        parkingLot.loadFromFile();

        setTitle("Campus Parking & Violation Tracker");
        setSize(900, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel northPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        northPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        northPanel.add(new JLabel("Vehicle Type:"));
        String[] types = {"Student", "Faculty", "Visitor"};
        typeBox = new JComboBox<String>(types);
        typeBox.addActionListener(this);
        northPanel.add(typeBox);

        northPanel.add(new JLabel("Plate Number:"));
        plateField = new JTextField();
        northPanel.add(plateField);

        northPanel.add(new JLabel("Owner Name:"));
        ownerField = new JTextField();
        northPanel.add(ownerField);

        northPanel.add(new JLabel("Hours Parked:"));
        hoursField = new JTextField();
        northPanel.add(hoursField);

        extraLabel = new JLabel("Extra Info (Student ID):");
        northPanel.add(extraLabel);
        extraField = new JTextField();
        northPanel.add(extraField);

        add(northPanel, BorderLayout.NORTH);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout());
        parkButton = new JButton("Park Vehicle");
        checkoutButton = new JButton("Checkout by Plate");
        violationButton = new JButton("Add Violation");
        saveExitButton = new JButton("Save & Exit");

        parkButton.addActionListener(this);
        checkoutButton.addActionListener(this);
        violationButton.addActionListener(this);
        saveExitButton.addActionListener(this);

        southPanel.add(parkButton);
        southPanel.add(checkoutButton);
        southPanel.add(violationButton);
        southPanel.add(saveExitButton);

        add(southPanel, BorderLayout.SOUTH);

        refreshDisplay();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void refreshDisplay() {
        displayArea.setText(parkingLot.getAllVehiclesString());
    }

    private void clearInputs() {
        plateField.setText("");
        ownerField.setText("");
        hoursField.setText("");
        extraField.setText("");
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == typeBox) {
            String selected = (String) typeBox.getSelectedItem();
            if (selected.equals("Student")) {
                extraLabel.setText("Extra Info (Student ID):");
            } else if (selected.equals("Faculty")) {
                extraLabel.setText("Extra Info (Department):");
            } else {
                extraLabel.setText("Extra Info (Phone):");
            }
        } else if (e.getSource() == parkButton) {
            handlePark();
        } else if (e.getSource() == checkoutButton) {
            handleCheckout();
        } else if (e.getSource() == violationButton) {
            handleViolation();
        } else if (e.getSource() == saveExitButton) {
            parkingLot.saveToFile();
            JOptionPane.showMessageDialog(this, "Records saved to parking.csv.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            System.exit(0);
        }
    }

    private void handlePark() {
        String type = (String) typeBox.getSelectedItem();
        String plate = plateField.getText().trim();
        String owner = ownerField.getText().trim();
        String hoursText = hoursField.getText().trim();
        String extra = extraField.getText().trim();

        if (plate.isEmpty() || owner.isEmpty() || hoursText.isEmpty() || extra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (parkingLot.findVehicle(plate) != null) {
            JOptionPane.showMessageDialog(this, "A vehicle with plate " + plate + " is already parked.", "Duplicate Plate", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double hours = Double.parseDouble(hoursText);
            if (hours <= 0) {
                JOptionPane.showMessageDialog(this, "Hours parked must be greater than 0.", "Invalid Hours", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vehicle v;
            if (type.equals("Student")) {
                v = new StudentCar(plate, owner, hours, extra);
            } else if (type.equals("Faculty")) {
                v = new FacultyCar(plate, owner, hours, extra);
            } else {
                v = new VisitorVehicle(plate, owner, hours, extra);
            }

            parkingLot.parkVehicle(v);
            clearInputs();
            refreshDisplay();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Hours Parked.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
        } catch (LotFullException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lot Full", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCheckout() {
        String plate = JOptionPane.showInputDialog(this, "Enter Plate Number to checkout:");
        if (plate == null) {
            return;
        }
        plate = plate.trim();
        if (plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Plate number cannot be empty.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Vehicle v = parkingLot.findVehicle(plate);
        if (v == null) {
            JOptionPane.showMessageDialog(this, "Vehicle with plate '" + plate + "' was not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double baseFee = v.calculateFee();
        int violations = v.getViolationCount();
        double fineTotal = violations * ParkingLot.VIOLATION_FINE;
        double total = parkingLot.checkoutVehicle(plate);

        String receipt = "Checkout Receipt\n"
                + "------------------------\n"
                + "Plate: " + v.getPlateNumber() + "\n"
                + "Owner: " + v.getOwnerName() + "\n"
                + String.format("Parking Fee: %.2f JD\n", baseFee)
                + String.format("Violations (%d x 5.00 JD): %.2f JD\n", violations, fineTotal)
                + "------------------------\n"
                + String.format("Total Due: %.2f JD", total);

        JOptionPane.showMessageDialog(this, receipt, "Checkout Receipt", JOptionPane.INFORMATION_MESSAGE);
        refreshDisplay();
    }

    private void handleViolation() {
        String plate = JOptionPane.showInputDialog(this, "Enter Plate Number to add a violation:");
        if (plate == null) {
            return;
        }
        plate = plate.trim();
        if (plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Plate number cannot be empty.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (parkingLot.addViolation(plate)) {
            JOptionPane.showMessageDialog(this, "Violation recorded for plate " + plate + " (5.00 JD fine added).", "Violation Added", JOptionPane.INFORMATION_MESSAGE);
            refreshDisplay();
        } else {
            JOptionPane.showMessageDialog(this, "Vehicle with plate '" + plate + "' was not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
