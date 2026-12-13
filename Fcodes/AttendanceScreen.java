import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendanceScreen {
    public static void showAttendance() {
        boolean admin = Session.isAdmin();
        JFrame frame = new JFrame("Attendance"); frame.setSize(980, 600); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); frame.setLayout(null);
        JLabel title = new JLabel("ATTENDANCE"); title.setBounds(30, 15, 200, 30); frame.add(title);
        JLabel employeeLabel = new JLabel("Employee:"); employeeLabel.setBounds(30, 55, 90, 25); frame.add(employeeLabel);
        JLabel employeeName = new JLabel(admin ? "All Employees (Admin)" : Session.getEmployeeId() + " - " + LeaveManagement.shared.getEmployeeName(Session.getEmployeeId()));
        employeeName.setBounds(120, 55, 350, 25); frame.add(employeeName);
        JLabel dateLabel = new JLabel("Date (yyyy-MM-dd):"); dateLabel.setBounds(30, 95, 140, 25); frame.add(dateLabel);
        JTextField dateField = new JTextField(); dateField.setBounds(170, 95, 170, 25); frame.add(dateField);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Present", "Late", "Absent"}); statusBox.setBounds(360, 95, 150, 25); frame.add(statusBox);
        JLabel inLabel = new JLabel("In:"); inLabel.setBounds(525, 95, 30, 25); frame.add(inLabel);
        JTextField clockInField = new JTextField(); clockInField.setBounds(555, 95, 70, 25); frame.add(clockInField);
        JLabel outLabel = new JLabel("Out:"); outLabel.setBounds(635, 95, 35, 25); frame.add(outLabel);
        JTextField clockOutField = new JTextField(); clockOutField.setBounds(670, 95, 70, 25); frame.add(clockOutField);
        JButton saveButton = new JButton("Save"); saveButton.setBounds(755, 95, 75, 28); frame.add(saveButton);
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee ID", "Name", "Date", "Status", "In", "Out", "Work Hrs", "OT Hrs", "Incomplete", "Risk Flag"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model); JScrollPane pane = new JScrollPane(table); pane.setBounds(30, 145, 890, 270); frame.add(pane);
        Runnable refresh = () -> {
            model.setRowCount(0);
            for (AttendanceRecord record : LeaveManagement.shared.getAttendanceRecords()) {
                if (admin || record.employeeId.equalsIgnoreCase(Session.getEmployeeId())) {
                    int absentCount = 0, lateCount = 0;
                    for (AttendanceRecord r : LeaveManagement.shared.getAttendanceRecords()) {
                        if (r.employeeId.equalsIgnoreCase(record.employeeId)) {
                            if (r.status.equals("Absent")) absentCount++;
                            if (r.status.equals("Late") || LeaveManagement.shared.isTardy(r)) lateCount++;
                        }
                    }
                    String risk = absentCount >= 3 || lateCount >= 3 ? "Frequent absence/tardiness" : "";
                    model.addRow(new Object[]{
                        record.employeeId, LeaveManagement.shared.getEmployeeName(record.employeeId),
                        record.date, record.status, record.clockIn, record.clockOut,
                        formatHours(LeaveManagement.shared.getWorkingMinutes(record)),
                        formatHours(LeaveManagement.shared.getOvertimeMinutes(record)),
                        LeaveManagement.shared.isIncomplete(record) ? "Yes" : "No", risk
                    });
                }
            }
        };
        refresh.run();
        saveButton.addActionListener(e -> {
            try {
            String id = Session.getEmployeeId();
            if (admin) {
                String[] employees = new String[Employee.employees.size()];
                for (int i = 0; i < employees.length; i++) employees[i] = Employee.employees.get(i).id + " - " + Employee.employees.get(i).name;
                if (employees.length == 0) { JOptionPane.showMessageDialog(frame, "No employees registered."); return; }
                String selected = (String) JOptionPane.showInputDialog(frame, "Select employee:", "Employee", JOptionPane.PLAIN_MESSAGE, null, employees, employees[0]);
                if (selected == null) return; id = selected.split(" - ")[0];
            }
            String error = LeaveManagement.shared.addAttendance(id, dateField.getText().trim(),
                (String) statusBox.getSelectedItem(), clockInField.getText(), clockOutField.getText());
            if (error != null) { JOptionPane.showMessageDialog(frame, error); return; }
            dateField.setText(""); clockInField.setText(""); clockOutField.setText("");
            refresh.run(); JOptionPane.showMessageDialog(frame, "Attendance saved.");
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Attendance could not be saved. Check the employee and date, then try again.",
                    "Attendance Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton scheduleButton = new JButton("Configure Schedule"); scheduleButton.setBounds(30, 430, 180, 30); frame.add(scheduleButton);
        scheduleButton.setVisible(admin);
        scheduleButton.addActionListener(e -> configureSchedule(frame));
        JButton summaryButton = new JButton("Daily/Monthly Summary"); summaryButton.setBounds(220, 430, 190, 30); frame.add(summaryButton);
        summaryButton.addActionListener(e -> showSummary(frame));
        JButton incompleteButton = new JButton("Incomplete Records"); incompleteButton.setBounds(420, 430, 170, 30); frame.add(incompleteButton);
        incompleteButton.addActionListener(e -> showIncomplete(frame));
        JButton back = new JButton("Back to Main Menu"); back.setBounds(600, 430, 180, 30); frame.add(back);
        back.addActionListener(e -> { frame.dispose(); MainMenu.showMenu(); });
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }

    private static String formatHours(int minutes) {
        return String.format("%.2f", minutes / 60.0);
    }

    private static void configureSchedule(JFrame parent) {
        if (Employee.employees.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No employees registered.");
            return;
        }
        String[] employees = new String[Employee.employees.size()];
        for (int i = 0; i < Employee.employees.size(); i++) {
            Employee e = Employee.employees.get(i);
            employees[i] = e.id + " - " + e.name;
        }
        String selected = (String) JOptionPane.showInputDialog(parent, "Employee", "Work Schedule",
            JOptionPane.PLAIN_MESSAGE, null, employees, employees[0]);
        if (selected == null) return;
        String id = selected.split(" - ")[0];
        LeaveManagement.WorkSchedule current = LeaveManagement.shared.getWorkSchedule(id);
        JTextField start = new JTextField(current.startTime);
        JTextField end = new JTextField(current.endTime);
        Object[] fields = {"Start (HH:mm)", start, "End (HH:mm)", end};
        if (JOptionPane.showConfirmDialog(parent, fields, "Configure Work Schedule",
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String error = LeaveManagement.shared.setWorkSchedule(id, start.getText(), end.getText());
        JOptionPane.showMessageDialog(parent, error == null ? "Work schedule saved." : error);
    }

    private static void showSummary(JFrame parent) {
        String date = JOptionPane.showInputDialog(parent, "Enter date (yyyy-MM-dd) or month (yyyy-MM):");
        if (date == null || date.trim().isEmpty()) return;
        date = date.trim();
        int present = 0, late = 0, absent = 0, working = 0, overtime = 0;
        for (AttendanceRecord r : LeaveManagement.shared.getAttendanceRecords()) {
            if (Session.isAdmin() || r.employeeId.equalsIgnoreCase(Session.getEmployeeId())) {
                boolean matches = date.length() == 7 ? r.date.startsWith(date) : r.date.equals(date);
                if (matches) {
                    if (r.status.equals("Present")) present++;
                    else if (r.status.equals("Late")) late++;
                    else if (r.status.equals("Absent")) absent++;
                    working += LeaveManagement.shared.getWorkingMinutes(r);
                    overtime += LeaveManagement.shared.getOvertimeMinutes(r);
                }
            }
        }
        JOptionPane.showMessageDialog(parent,
            "Summary for " + date + "\nPresent: " + present + "\nLate: " + late
            + "\nAbsent: " + absent + "\nWorking hours: " + formatHours(working)
            + "\nOvertime: " + formatHours(overtime));
    }

    private static void showIncomplete(JFrame parent) {
        StringBuilder text = new StringBuilder();
        for (AttendanceRecord r : LeaveManagement.shared.getAttendanceRecords()) {
            if ((Session.isAdmin() || r.employeeId.equalsIgnoreCase(Session.getEmployeeId()))
                    && LeaveManagement.shared.isIncomplete(r)) {
                text.append(r.employeeId).append(" - ").append(r.date)
                    .append(" (missing ").append(r.clockIn.isEmpty() ? "clock in" : "clock out")
                    .append(")\n");
            }
        }
        JOptionPane.showMessageDialog(parent, text.length() == 0
            ? "No incomplete attendance records." : text.toString(),
            "Incomplete Attendance", JOptionPane.INFORMATION_MESSAGE);
    }
}
