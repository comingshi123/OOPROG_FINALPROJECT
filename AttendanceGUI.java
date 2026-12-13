
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;

public class AttendanceGUI {
    static HashMap<String, Employee> active = new HashMap<>(); // naka Time-In pa
    static ArrayList<String> history = new ArrayList<>();
    static JTextArea area = new JTextArea(15, 45);

    static class Employee {
        private static final LocalTime SHIFT_START = LocalTime.of(9, 0);
        private static final double REGULAR_HOURS = 8.0;

        String id;
        String name;
        LocalTime timeIn;
        LocalTime timeOut;
        String status = "Present";

        Employee(String id, String name) {
            this.id = id;
            this.name = name;
        }

        void timeIn() {
            this.timeIn = LocalTime.now();
            this.status = this.timeIn.isAfter(SHIFT_START) ? "Late" : "Present";
        }

        void timeOut() {
            this.timeOut = LocalTime.now();
            if (this.timeIn == null) {
                this.timeIn = this.timeOut;
            }
        }

        double getHours() {
            if (timeIn == null || timeOut == null) {
                return 0.0;
            }
            Duration duration = Duration.between(timeIn, timeOut);
            if (duration.isNegative()) {
                duration = duration.plusHours(24);
            }
            return duration.toMinutes() / 60.0;
        }

        double getOT() {
            return Math.max(0.0, getHours() - REGULAR_HOURS);
        }
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Group 2 - Attendance Management");
        f.setSize(550, 520);
        f.setLayout(new FlowLayout());
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextField txtID = new JTextField(10);
        JTextField txtName = new JTextField(10);
        JTextField txtSearch = new JTextField(10);
        JComboBox<String> filter = new JComboBox<>(new String[]{"All", "Present", "Late"});
        JLabel lblStatus = new JLabel("Status: -");

        JButton btnIn = new JButton("TIME-IN");
        JButton btnOut = new JButton("TIME-OUT");
        JButton btnSearch = new JButton("SEARCH");
        JButton btnShowAll = new JButton("SHOW ALL");

        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");

        btnIn.addActionListener(e -> {
            String id = txtID.getText().trim();
            String name = txtName.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(f, "Enter ID and Name!");
                return;
            }
            if (active.containsKey(id)) {
                JOptionPane.showMessageDialog(f, "Already Time-In! No duplicate.");
                return;
            }
            Employee emp = new Employee(id, name);
            emp.timeIn();
            active.put(id, emp);
            String r = "IN | " + LocalDate.now() + " " + emp.timeIn.format(tf) + " | " + id + " - " + name + " | " + emp.status;
            history.add(r);
            lblStatus.setText("Status: " + emp.status + " - Time-In: " + emp.timeIn.format(tf));
            area.setText(r + "\n" + area.getText());
        });

        btnOut.addActionListener(e -> {
            String id = txtID.getText().trim();
            if (!active.containsKey(id)) {
                JOptionPane.showMessageDialog(f, "No Time-In found! Cannot Time-Out.");
                return;
            }
            Employee emp = active.remove(id);
            emp.timeOut();
            String r = "OUT | " + LocalDate.now() + " " + emp.timeOut.format(tf) + " | " + id + " - " + emp.name + " | " + emp.status +
                       " | Hours: " + String.format("%.2f", emp.getHours()) +
                       " | OT: " + String.format("%.2f", emp.getOT());
            history.add(r);
            lblStatus.setText("Time-Out: " + emp.timeOut.format(tf) + " | Hours: " + String.format("%.2f", emp.getHours()) + " | OT: " + String.format("%.2f", emp.getOT()));
            area.setText(r + "\n" + area.getText());
        });

        btnSearch.addActionListener(e -> {
            String key = txtSearch.getText().trim();
            String stat = (String) filter.getSelectedItem();
            area.setText("");
            for (String h : history) {
                if ((key.isEmpty() || h.contains(key)) && ("All".equals(stat) || h.contains(stat))) {
                    area.setText(area.getText() + h + "\n");
                }
            }
            if (area.getText().isEmpty()) {
                area.setText("No record found.");
            }
        });

        btnShowAll.addActionListener(e -> {
            area.setText("");
            for (String h : history) {
                area.setText(area.getText() + h + "\n");
            }
        });

        f.add(new JLabel("Emp ID:")); f.add(txtID);
        f.add(new JLabel("Name:")); f.add(txtName);
        f.add(btnIn); f.add(btnOut);
        f.add(lblStatus);
        f.add(new JLabel("Search ID/Date:")); f.add(txtSearch);
        f.add(filter); f.add(btnSearch); f.add(btnShowAll);
        f.add(new JScrollPane(area));
        f.setVisible(true);
    }
}