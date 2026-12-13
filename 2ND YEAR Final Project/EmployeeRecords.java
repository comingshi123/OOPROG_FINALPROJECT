import javax.swing.*;

public class EmployeeRecords {
    public static void showEmployeeRecords() {
        JFrame frame = new JFrame("Employee Records");
        frame.setSize(730, 550);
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

        JButton addButton = new JButton("Add Employee");
        addButton.setBounds(140, 230, 150, 30);
        frame.add(addButton);

        JButton editButton = new JButton("Edit Selected");
        editButton.setBounds(300, 230, 130, 30);
        frame.add(editButton);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setBounds(440, 230, 130, 30);
        frame.add(deleteButton);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBounds(30, 450, 180, 30);
        frame.add(backButton);

        JLabel listLabel = new JLabel("Saved employees:");
        listLabel.setBounds(30, 275, 200, 25);
        frame.add(listLabel);

        DefaultListModel<Employee> model = new DefaultListModel<>();
        for (Employee employee : Employee.employees) {
            model.addElement(employee);
        }

        JList<Employee> employeeList = new JList<>(model);
        employeeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(employeeList);
        scrollPane.setBounds(30, 305, 510, 130);
        frame.add(scrollPane);

        addButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String job = jobField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || job.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                    "Employee ID, name, and job title are required.");
                return;
            }

            for (Employee employee : Employee.employees) {
                if (employee.id.equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(frame,
                        "That employee ID is already in use.");
                    return;
                }
            }

            Employee employee = new Employee(id, name, job, phone);
            Employee.employees.add(employee);
            model.addElement(employee);

            idField.setText("");
            nameField.setText("");
            jobField.setText("");
            phoneField.setText("");
        });

        editButton.addActionListener(e -> {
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
        });

        deleteButton.addActionListener(e -> {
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
        });

        backButton.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
