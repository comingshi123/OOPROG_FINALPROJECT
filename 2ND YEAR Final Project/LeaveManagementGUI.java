import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LeaveManagementGUI {
    private LeaveManagement manager = LeaveManagement.shared;
    private JFrame frame = new JFrame("Leave Requests");

    private JComboBox<String> employeeBox = new JComboBox<>();
    private JComboBox<String> typeBox = new JComboBox<>(LeaveManagement.LEAVE_TYPES);
    private JTextField startField = new JTextField();
    private JTextField endField = new JTextField();
    private JTextField reasonField = new JTextField();
    private JTable table;
    private DefaultTableModel model;

    private String filterId = null;   // null means show everyone's requests

    public static void showLeaveScreen() {
        new LeaveManagementGUI();
    }

    private LeaveManagementGUI() {
        frame.setSize(900, 590);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("LEAVE REQUESTS");
        title.setBounds(30, 15, 300, 30);
        frame.add(title);

        JLabel employeeLabel = new JLabel("Employee:");
        employeeLabel.setBounds(30, 55, 130, 25);
        frame.add(employeeLabel);
        for (Employee e : Employee.employees) {
            employeeBox.addItem(e.id + " - " + e.name);
        }
        employeeBox.setBounds(170, 55, 230, 25);
        frame.add(employeeBox);

        JLabel typeLabel = new JLabel("Leave type:");
        typeLabel.setBounds(450, 55, 110, 25);
        frame.add(typeLabel);
        typeBox.setBounds(560, 55, 300, 25);
        frame.add(typeBox);

        JLabel startLabel = new JLabel("Start (yyyy-MM-dd):");
        startLabel.setBounds(30, 95, 140, 25);
        frame.add(startLabel);
        startField.setBounds(170, 95, 230, 25);
        frame.add(startField);

        JLabel endLabel = new JLabel("End (yyyy-MM-dd):");
        endLabel.setBounds(450, 95, 110, 25);
        frame.add(endLabel);
        endField.setBounds(560, 95, 300, 25);
        frame.add(endField);

        JLabel reasonLabel = new JLabel("Reason:");
        reasonLabel.setBounds(30, 135, 130, 25);
        frame.add(reasonLabel);
        reasonField.setBounds(170, 135, 690, 25);
        frame.add(reasonField);

        JButton submitButton = new JButton("Submit Request");
        submitButton.setBounds(30, 175, 150, 30);
        frame.add(submitButton);

        JButton viewMineButton = new JButton("View My Requests");
        viewMineButton.setBounds(190, 175, 160, 30);
        frame.add(viewMineButton);

        JButton viewAllButton = new JButton("View All Requests");
        viewAllButton.setBounds(360, 175, 160, 30);
        frame.add(viewAllButton);

        JButton balanceButton = new JButton("Check Balance");
        balanceButton.setBounds(530, 175, 140, 30);
        frame.add(balanceButton);

        // Table (cells cannot be edited)
        model = new DefaultTableModel(new String[]{"Request ID", "Employee ID", "Name",
                "Leave Type", "Start", "End", "Days", "Reason", "Status"}, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 220, 830, 270);
        frame.add(scrollPane);

        JButton approveButton = new JButton("Approve Selected");
        approveButton.setBounds(30, 505, 160, 30);
        frame.add(approveButton);

        JButton rejectButton = new JButton("Reject Selected");
        rejectButton.setBounds(200, 505, 160, 30);
        frame.add(rejectButton);

        JLabel adminNote = new JLabel("Only the admin account can approve or reject");
        adminNote.setBounds(370, 505, 300, 30);
        frame.add(adminNote);

        // Only the admin can use these two buttons
        approveButton.setEnabled(Session.isAdmin());
        rejectButton.setEnabled(Session.isAdmin());

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBounds(680, 505, 180, 30);
        frame.add(backButton);

        submitButton.addActionListener(e -> submitRequest());

        viewMineButton.addActionListener(e -> {
            filterId = Employee.employees.get(employeeBox.getSelectedIndex()).id;
            refreshTable();
        });

        viewAllButton.addActionListener(e -> {
            filterId = null;
            refreshTable();
        });

        balanceButton.addActionListener(e -> {
            Employee emp = Employee.employees.get(employeeBox.getSelectedIndex());
            JOptionPane.showMessageDialog(frame,
                    emp.name + " has " + emp.leaveBalance + " leave day(s) remaining.");
        });

        approveButton.addActionListener(e -> decide(true));
        rejectButton.addActionListener(e -> decide(false));

        backButton.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        refreshTable();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void submitRequest() {
        Employee emp = Employee.employees.get(employeeBox.getSelectedIndex());
        String error = manager.submitLeaveRequest(emp.id, (String) typeBox.getSelectedItem(),
                startField.getText().trim(), endField.getText().trim(), reasonField.getText());

        if (error != null) {
            JOptionPane.showMessageDialog(frame, error);
            return;
        }

        JOptionPane.showMessageDialog(frame, "Leave request submitted. Status: Pending.");
        startField.setText("");
        endField.setText("");
        reasonField.setText("");
        filterId = emp.id;
        refreshTable();
    }

    private void decide(boolean approve) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select a request in the table first.");
            return;
        }

        int requestId = (int) model.getValueAt(row, 0);
        String error;
        if (approve) {
            error = manager.approveLeaveRequest(requestId);
        } else {
            error = manager.rejectLeaveRequest(requestId);
        }

        if (error != null) {
            JOptionPane.showMessageDialog(frame, error);
        } else {
            JOptionPane.showMessageDialog(frame, approve ? "Request approved." : "Request rejected.");
            refreshTable();
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (LeaveRequest r : manager.getLeaveRequests()) {
            if (filterId != null && !r.getEmployeeId().equalsIgnoreCase(filterId)) {
                continue;
            }
            model.addRow(new Object[]{r.getRequestId(), r.getEmployeeId(),
                    manager.getEmployeeName(r.getEmployeeId()), r.getLeaveType(),
                    r.getStartDate(), r.getEndDate(), r.getNumberOfDays(),
                    r.getReason(), r.getLeaveStatus()});
        }
    }
}
