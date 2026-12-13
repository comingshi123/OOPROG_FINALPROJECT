import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendanceScreen {
    public static void showAttendance() {
        boolean admin = Session.isAdmin();
        JFrame frame = new JFrame("Attendance"); frame.setSize(760, 550); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); frame.setLayout(null);
        JLabel title = new JLabel("ATTENDANCE"); title.setBounds(30, 15, 200, 30); frame.add(title);
        JLabel employeeLabel = new JLabel("Employee:"); employeeLabel.setBounds(30, 55, 90, 25); frame.add(employeeLabel);
        JLabel employeeName = new JLabel(admin ? "All Employees (Admin)" : Session.getEmployeeId() + " - " + LeaveManagement.shared.getEmployeeName(Session.getEmployeeId()));
        employeeName.setBounds(120, 55, 350, 25); frame.add(employeeName);
        JLabel dateLabel = new JLabel("Date (yyyy-MM-dd):"); dateLabel.setBounds(30, 95, 140, 25); frame.add(dateLabel);
        JTextField dateField = new JTextField(); dateField.setBounds(170, 95, 170, 25); frame.add(dateField);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Present", "Late", "Absent"}); statusBox.setBounds(360, 95, 150, 25); frame.add(statusBox);
        JButton saveButton = new JButton("Save Attendance"); saveButton.setBounds(530, 95, 170, 28); frame.add(saveButton);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Employee ID", "Name", "Date", "Status"}, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); JScrollPane pane = new JScrollPane(table); pane.setBounds(30, 145, 670, 270); frame.add(pane);
        Runnable refresh = () -> {
            model.setRowCount(0);
            for (AttendanceRecord record : LeaveManagement.shared.getAttendanceRecords()) {
                if (admin || record.employeeId.equalsIgnoreCase(Session.getEmployeeId()))
                    model.addRow(new Object[]{record.employeeId, LeaveManagement.shared.getEmployeeName(record.employeeId), record.date, record.status});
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
            String error = LeaveManagement.shared.addAttendance(id, dateField.getText().trim(), (String) statusBox.getSelectedItem());
            if (error != null) { JOptionPane.showMessageDialog(frame, error); return; }
            dateField.setText(""); refresh.run(); JOptionPane.showMessageDialog(frame, "Attendance saved.");
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Attendance could not be saved. Check the employee and date, then try again.",
                    "Attendance Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton back = new JButton("Back to Main Menu"); back.setBounds(30, 430, 180, 30); frame.add(back);
        back.addActionListener(e -> { frame.dispose(); MainMenu.showMenu(); });
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}
