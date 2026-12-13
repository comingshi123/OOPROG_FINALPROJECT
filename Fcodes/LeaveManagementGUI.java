import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LeaveManagementGUI {
    private LeaveManagement manager = LeaveManagement.shared;
    private JFrame frame = new JFrame("Leave Requests");

    private JComboBox<String> typeBox = new JComboBox<>(LeaveManagement.LEAVE_TYPES);
    private JTextField startField = new JTextField();
    private JTextField endField = new JTextField();
    private JTextField reasonField = new JTextField();

    private DefaultTableModel model = new DefaultTableModel(
        new String[]{"Request ID", "Employee ID", "Employee Name",
            "Leave Type", "Start", "End", "Days", "Reason", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private JTable table = new JTable(model);
    private boolean showingAll = true;

    public static void showLeaveScreen() {
        new LeaveManagementGUI();
    }

    private LeaveManagementGUI() {
        boolean admin = Session.isAdmin();

        frame.setSize(1000, 720);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel(admin ? "MANAGE LEAVE REQUESTS" : "MY LEAVE REQUESTS");
        title.setBounds(30, 15, 350, 30);
        frame.add(title);

        if (!admin) {
            JLabel employeeLabel = new JLabel("Employee:");
            employeeLabel.setBounds(30, 55, 100, 25);
            frame.add(employeeLabel);

            JLabel employeeName = new JLabel(
                Session.getEmployeeId() + " - " +
                manager.getEmployeeName(Session.getEmployeeId())
            );
            employeeName.setBounds(140, 55, 400, 25);
            frame.add(employeeName);

            JLabel typeLabel = new JLabel("Leave type:");
            typeLabel.setBounds(30, 95, 100, 25);
            frame.add(typeLabel);

            typeBox.setBounds(140, 95, 250, 25);
            frame.add(typeBox);

            JLabel startLabel = new JLabel("Start (yyyy-MM-dd):");
            startLabel.setBounds(420, 95, 140, 25);
            frame.add(startLabel);

            startField.setBounds(560, 95, 280, 25);
            frame.add(startField);

            JLabel endLabel = new JLabel("End (yyyy-MM-dd):");
            endLabel.setBounds(30, 135, 140, 25);
            frame.add(endLabel);

            endField.setBounds(140, 135, 250, 25);
            frame.add(endField);

            JLabel reasonLabel = new JLabel("Reason:");
            reasonLabel.setBounds(420, 135, 100, 25);
            frame.add(reasonLabel);

            reasonField.setBounds(560, 135, 280, 25);
            frame.add(reasonField);

            JButton submit = new JButton("Submit Request");
            submit.setBounds(30, 180, 160, 30);
            frame.add(submit);

            JButton balance = new JButton("Check Balance");
            balance.setBounds(200, 180, 150, 30);
            frame.add(balance);

            submit.addActionListener(e -> {
                try {
                String error = manager.submitLeaveRequest(
                    Session.getEmployeeId(),
                    (String) typeBox.getSelectedItem(),
                    startField.getText().trim(),
                    endField.getText().trim(),
                    reasonField.getText().trim()
                );

                if (error != null) {
                    JOptionPane.showMessageDialog(frame, error);
                    return;
                }

                startField.setText("");
                endField.setText("");
                reasonField.setText("");

                refresh();
                JOptionPane.showMessageDialog(frame, "Leave request submitted.");
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(frame,
                        "The leave request could not be submitted. Check your entries and try again.",
                        "Leave Request Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            balance.addActionListener(e ->
                JOptionPane.showMessageDialog(frame,
                    "Remaining leave balance: " +
                    manager.getLeaveBalance(Session.getEmployeeId()) + " day(s).")
            );
        }

        int tableY = admin ? 145 : 255;

        if (admin) {
            JButton myRequests = new JButton("View My Requests");
            myRequests.setBounds(30, 55, 170, 30);
            frame.add(myRequests);

            JButton allRequests = new JButton("View All Requests");
            allRequests.setBounds(210, 55, 170, 30);
            frame.add(allRequests);

            myRequests.addActionListener(e -> {
                showingAll = false;
                refresh();
            });

            allRequests.addActionListener(e -> {
                showingAll = true;
                refresh();
            });

            JLabel adminLabel = new JLabel("Select a request to approve or reject:");
            adminLabel.setBounds(30, 105, 400, 25);
            frame.add(adminLabel);
        } else {
            JLabel listLabel = new JLabel("Your submitted requests:");
            listLabel.setBounds(30, 225, 250, 25);
            frame.add(listLabel);
        }

        JScrollPane pane = new JScrollPane(table);
        pane.setBounds(30, tableY, 880, 290);
        frame.add(pane);

        if (admin) {
            JButton approve = new JButton("Approve Selected");
            approve.setBounds(30, 455, 160, 30);
            frame.add(approve);

            JButton reject = new JButton("Reject Selected");
            reject.setBounds(200, 455, 160, 30);
            frame.add(reject);

            approve.addActionListener(e -> updateRequest(true));
            reject.addActionListener(e -> updateRequest(false));
        }

        JButton back = new JButton("Back to Main Menu");
        back.setBounds(30, 530, 180, 30);
        frame.add(back);

        back.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        refresh();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refresh() {
        model.setRowCount(0);

        for (LeaveRequest r : manager.getLeaveRequests()) {
            boolean show = Session.isAdmin()
                ? showingAll || r.getEmployeeId().equalsIgnoreCase(Session.getEmployeeId())
                : r.getEmployeeId().equalsIgnoreCase(Session.getEmployeeId());

            if (show) {
                model.addRow(new Object[]{
                    r.getRequestId(),
                    r.getEmployeeId(),
                    manager.getEmployeeName(r.getEmployeeId()),
                    r.getLeaveType(),
                    r.getStartDate(),
                    r.getEndDate(),
                    r.getNumberOfDays(),
                    r.getReason(),
                    r.getLeaveStatus()
                });
            }
        }
    }

    private void updateRequest(boolean approve) {
        if (!Session.isAdmin()) {
            JOptionPane.showMessageDialog(frame, "Admin only.");
            return;
        }

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select a leave request first.");
            return;
        }

        try {
            int id = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
            String error = approve
                ? manager.approveLeaveRequest(id)
                : manager.rejectLeaveRequest(id);

            if (error != null) {
                JOptionPane.showMessageDialog(frame, error);
            } else {
                JOptionPane.showMessageDialog(frame,
                    approve ? "Request approved." : "Request rejected.");
            }
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,
                "The selected request ID is not a valid number. Refresh the list and try again.",
                "Invalid Request ID", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(frame,
                "The request could not be updated. Please refresh the list and try again.",
                "Leave Management Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
