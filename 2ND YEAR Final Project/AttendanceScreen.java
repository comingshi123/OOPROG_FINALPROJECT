import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AttendanceScreen {
    public static void showAttendance() {
        JFrame frame = new JFrame("Attendance");
        frame.setSize(700, 480);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel employeeLabel = new JLabel("Employee:");
        employeeLabel.setBounds(30, 30, 90, 25);
        frame.add(employeeLabel);

        JComboBox<String> employeeBox = new JComboBox<>();
        for (Employee employee : Employee.employees) {
            employeeBox.addItem(employee.id + " - " + employee.name);
        }
        employeeBox.setBounds(120, 30, 300, 25);
        frame.add(employeeBox);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setBounds(440, 30, 50, 25);
        frame.add(dateLabel);

        JTextField dateField = new JTextField();
        dateField.setBounds(490, 30, 150, 25);
        frame.add(dateField);

        JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Present", "Late", "Absent"});
        statusBox.setBounds(120, 70, 300, 25);
        frame.add(statusBox);

        JButton saveButton = new JButton("Save Attendance");
        saveButton.setBounds(440, 70, 200, 30);
        frame.add(saveButton);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee ID", "Name", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 120, 610, 260);
        frame.add(scrollPane);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (AttendanceRecord record : LeaveManagement.shared.getAttendanceRecords()) {
                model.addRow(new Object[]{
                    record.employeeId,
                    LeaveManagement.shared.getEmployeeName(record.employeeId),
                    record.date,
                    record.status
                });
            }
        };
        refresh.run();

        saveButton.addActionListener(e -> {
            if (employeeBox.getSelectedIndex() == -1) {
                JOptionPane.showMessageDialog(frame, "Select an employee.");
                return;
            }

            Employee employee = Employee.employees.get(employeeBox.getSelectedIndex());
            String error = LeaveManagement.shared.addAttendance(
                employee.id,
                dateField.getText().trim(),
                (String) statusBox.getSelectedItem()
            );

            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
                return;
            }

            dateField.setText("");
            refresh.run();
            JOptionPane.showMessageDialog(frame, "Attendance saved.");
        });

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBounds(30, 395, 180, 30);
        frame.add(backButton);
        backButton.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
