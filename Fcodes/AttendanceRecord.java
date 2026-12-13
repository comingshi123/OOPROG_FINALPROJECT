import javax.swing.*;

public class EmployeeRecords {
    public static void showEmployeeRecords() {
        if (!Session.isAdmin()) { 
            JOptionPane.showMessageDialog(null, "Only admins can access Employee Records."); 
            return; 
        }
        JFrame frame = new JFrame("Employee Records");
        frame.setSize(730, 570);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("Add / Delete Employee");
        title.setBounds(30, 20, 200, 30);
        frame.add(title);

        JLabel idLabel = new JLabel("Employee ID:");
        idLabel.setBounds(30, 70, 100, 25);
        frame.add(idLabel);
        JTextField idField = new JTextField();
        idField.setBounds(140, 70, 400, 25);
        frame.add(idField);

        JLabel nameLabel = new JLabel("Full name:");
        nameLabel.setBounds(30, 110, 100, 25);
        frame.add(nameLabel);
        JTextField nameField = new JTextField();
        nameField.setBounds(140, 110, 400, 25);
        frame.add(nameField);

        JLabel jobLabel = new JLabel("Job title:");
        jobLabel.setBounds(30, 150, 100, 25);
        frame.add(jobLabel);
        JTextField jobField = new JTextField();
        jobField.setBounds(140, 150, 400, 25);
        frame.add(jobField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(30, 190, 100, 25);
        frame.add(phoneLabel);
        JTextField phoneField = new JTextField();
        phoneField.setBounds(140, 190, 400, 25);
        frame.add(phoneField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 225, 100, 25);
        frame.add(emailLabel);
        JTextField emailField = new JTextField();
        emailField.setBounds(140, 225, 400, 25);
        frame.add(emailField);

        JButton addButton = new JButton("Add Employee");
        addButton.setBounds(140, 260, 150, 30);
        frame.add(addButton);

        JButton editButton = new JButton("Edit Selected");
        editButton.setBounds(300, 260, 130, 30);
        frame.add(editButton);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setBounds(440, 260, 130, 30);
        frame.add(deleteButton);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBounds(30, 465, 180, 30);
        frame.add(backButton);

        JLabel listLabel = new JLabel("Saved employees:");
        listLabel.setBounds(30, 305, 200, 25);
        frame.add(listLabel);

        DefaultListModel<Employee> model = new DefaultListModel<>();
        for (Employee employee : Employee.employees) {
            model.addElement(employee);
        }

        JList<Employee> employeeList = new JList<>(model);
        employeeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(employeeList);
        scrollPane.setBounds(30, 335, 510, 110);
        frame.add(scrollPane);

        addButton.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String job = jobField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();

                if (id.isEmpty() || name.isEmpty() || job.isEmpty()) {
                    throw new InvalidEmployeeDataException("Employee ID, name, and job title are required.");
                }
                if (!id.matches("[A-Za-z0-9_-]+")) {
                    throw new InvalidEmployeeDataException("Employee ID may contain only letters, numbers, _ or -.");
                }
                for (Employee employee : Employee.employees) {
                    if (employee.id.equalsIgnoreCase(id)) {
                        throw new InvalidEmployeeDataException("That employee ID is already in use.");
                    }
                }

                Employee employee = new Employee(id, name, job, phone, email);
                Employee.employees.add(employee);
                model.addElement(employee);
                idField.setText(""); nameField.setText(""); jobField.setText("");
                phoneField.setText(""); emailField.setText("");
            } catch (InvalidEmployeeDataException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid Employee Data", JOptionPane.WARNING_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame, "Could not add the employee. Please check the information and try again.",
                    "Employee Record Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        editButton.addActionListener(e -> {
            try {
            int index = employeeList.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(frame,
                    "Select an employee from the list first.");
                return;
            }

            Employee updated = EmployeeEditDialog.edit(frame, model.get(index));
            if (updated != null) {
                Employee.employees.set(index, updated);
                model.set(index, updated);
            }
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame, "Could not edit the selected employee. Please try again.");
            }
        });

        deleteButton.addActionListener(e -> {
            try {
            int index = employeeList.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(frame,
                    "Select an employee from the list first.");
                return;
            }

            Employee selected = model.get(index);
            int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Delete " + selected.name + " (" + selected.id + ")?",
                "Delete Employee",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                String deletedId = selected.id;
                LeaveManagement.shared.getLeaveRequests().removeIf(request ->
                    request.getEmployeeId().equalsIgnoreCase(deletedId));
                LeaveManagement.shared.getAttendanceRecords().removeIf(record ->
                    record.employeeId.equalsIgnoreCase(deletedId));
                Employee.employees.remove(index);
                model.remove(index);
                employeeList.clearSelection();
                JOptionPane.showMessageDialog(frame,
                    "Employee deleted successfully.");
            }
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame, "Could not delete the selected employee. Please try again.");
            }
        });

        backButton.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
