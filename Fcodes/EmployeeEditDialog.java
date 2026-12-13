import javax.swing.*;
import java.awt.GridLayout;

public class EmployeeEditDialog {
    public static Employee edit(JFrame frame, Employee employee) {
        if (employee == null) {
            return null;
        }

        JTextField idField = new JTextField(employee.id);
        JTextField nameField = new JTextField(employee.name);
        JTextField jobField = new JTextField(employee.jobTitle);
        JTextField phoneField = new JTextField(employee.phone);
        JTextField emailField = new JTextField(employee.email);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Employee ID:"));
        panel.add(idField);
        panel.add(new JLabel("Full name:"));
        panel.add(nameField);
        panel.add(new JLabel("Job title:"));
        panel.add(jobField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                frame, panel, "Edit Employee",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String job = jobField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || job.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                    "Employee ID, name, and job title are required.");
                continue;
            }

            boolean duplicate = false;
            for (Employee existing : Employee.employees) {
                if (existing != employee && existing.id.equalsIgnoreCase(id)) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                JOptionPane.showMessageDialog(frame,
                    "That employee ID is already in use.");
                continue;
            }

            String oldId = employee.id;

            employee.id = id;
            employee.name = name;
            employee.jobTitle = job;
            employee.phone = phone;
            employee.email = email;

            // Leave requests use employee IDs as references, so migrate them
            // when the ID is changed instead of leaving them orphaned.
            if (!oldId.equalsIgnoreCase(id)) {
                for (LeaveRequest request : LeaveManagement.shared.getLeaveRequests()) {
                    if (request.getEmployeeId().equalsIgnoreCase(oldId)) {
                        request.setEmployeeId(id);
                    }
                }
                for (AttendanceRecord record : LeaveManagement.shared.getAttendanceRecords()) {
                    if (record.employeeId.equalsIgnoreCase(oldId)) {
                        record.setEmployeeId(id);
                    }
                }
            }

            return employee;
        }
    }
}
