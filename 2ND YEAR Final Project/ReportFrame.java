import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.ArrayList;

public class ReportFrame {
    private LeaveManagement manager = LeaveManagement.shared;
    private JFrame frame = new JFrame("Leave & Attendance Reports");

    private JComboBox<String> employeeBox = new JComboBox<>();
    private JTextField fromField = new JTextField();
    private JTextField toField = new JTextField();
    private JLabel approvedLabel = new JLabel("Approved: 0");
    private JLabel rejectedLabel = new JLabel("Rejected: 0");
    private JLabel pendingLabel = new JLabel("Pending: 0");

    private DefaultTableModel summaryModel = new DefaultTableModel(new String[]{
            "Employee ID", "Name", "Leave Balance", "Present", "Late", "Absent", "Approved Leaves"}, 0);
    private DefaultTableModel requestModel = new DefaultTableModel(new String[]{
            "Request ID", "Employee ID", "Name", "Leave Type", "Start", "End", "Days", "Reason", "Status"}, 0);

    private ArrayList<LeaveRequest> shownRequests = new ArrayList<>();
    private String filterText = "";

    public static void showReport() {
        new ReportFrame();
    }

    private ReportFrame() {
        frame.setSize(1000, 660);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("LEAVE & ATTENDANCE REPORTS");
        title.setBounds(30, 15, 400, 30);
        frame.add(title);

        JLabel employeeLabel = new JLabel("Employee:");
        employeeLabel.setBounds(30, 55, 70, 25);
        frame.add(employeeLabel);
        employeeBox.addItem("All Employees");
        for (Employee e : Employee.employees) {
            employeeBox.addItem(e.id + " - " + e.name);
        }
        employeeBox.setBounds(100, 55, 220, 25);
        frame.add(employeeBox);

        JLabel fromLabel = new JLabel("From (yyyy-MM-dd):");
        fromLabel.setBounds(335, 55, 120, 25);
        frame.add(fromLabel);
        fromField.setBounds(455, 55, 90, 25);
        frame.add(fromField);

        JLabel toLabel = new JLabel("To:");
        toLabel.setBounds(555, 55, 25, 25);
        frame.add(toLabel);
        toField.setBounds(585, 55, 90, 25);
        frame.add(toField);

        JButton applyButton = new JButton("Apply Filter");
        applyButton.setBounds(690, 55, 105, 25);
        frame.add(applyButton);

        JButton resetButton = new JButton("Reset");
        resetButton.setBounds(800, 55, 70, 25);
        frame.add(resetButton);

        JButton exportButton = new JButton("Export...");
        exportButton.setBounds(875, 55, 85, 25);
        frame.add(exportButton);

        approvedLabel.setBounds(30, 95, 160, 25);
        frame.add(approvedLabel);
        rejectedLabel.setBounds(200, 95, 160, 25);
        frame.add(rejectedLabel);
        pendingLabel.setBounds(370, 95, 160, 25);
        frame.add(pendingLabel);

        JLabel summaryLabel = new JLabel("Leave balances and attendance summary:");
        summaryLabel.setBounds(30, 130, 400, 25);
        frame.add(summaryLabel);
        JScrollPane summaryPane = new JScrollPane(new JTable(summaryModel));
        summaryPane.setBounds(30, 158, 930, 170);
        frame.add(summaryPane);

        JLabel requestLabel = new JLabel("Leave requests:");
        requestLabel.setBounds(30, 338, 300, 25);
        frame.add(requestLabel);
        JScrollPane requestPane = new JScrollPane(new JTable(requestModel));
        requestPane.setBounds(30, 366, 930, 190);
        frame.add(requestPane);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBounds(30, 575, 180, 30);
        frame.add(backButton);

        applyButton.addActionListener(e -> applyFilter());

        resetButton.addActionListener(e -> {
            employeeBox.setSelectedIndex(0);
            fromField.setText("");
            toField.setText("");
            applyFilter();
        });

        exportButton.addActionListener(e -> exportReport());

        backButton.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        applyFilter();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Fills both tables using the employee and date filters
    private void applyFilter() {
        String from = fromField.getText().trim();
        String to = toField.getText().trim();

        if (!from.isEmpty() && !LeaveRequest.isValidDate(from)) {
            JOptionPane.showMessageDialog(frame, "The 'From' date must be yyyy-MM-dd.");
            return;
        }
        if (!to.isEmpty() && !LeaveRequest.isValidDate(to)) {
            JOptionPane.showMessageDialog(frame, "The 'To' date must be yyyy-MM-dd.");
            return;
        }
        if (!from.isEmpty() && !to.isEmpty() && to.compareTo(from) < 0) {
            JOptionPane.showMessageDialog(frame, "The 'To' date cannot be before the 'From' date.");
            return;
        }

        Employee chosen = null;
        if (employeeBox.getSelectedIndex() > 0) {
            chosen = Employee.employees.get(employeeBox.getSelectedIndex() - 1);
        }

        // Leave requests that match the filter
        shownRequests = new ArrayList<>();
        requestModel.setRowCount(0);
        for (LeaveRequest r : manager.getLeaveRequests()) {
            boolean show = true;
            if (chosen != null && !r.getEmployeeId().equalsIgnoreCase(chosen.id)) {
                show = false;
            }
            if (!to.isEmpty() && r.getStartDate().compareTo(to) > 0) {
                show = false;
            }
            if (!from.isEmpty() && r.getEndDate().compareTo(from) < 0) {
                show = false;
            }
            if (show) {
                shownRequests.add(r);
                requestModel.addRow(new Object[]{r.getRequestId(), r.getEmployeeId(),
                        manager.getEmployeeName(r.getEmployeeId()), r.getLeaveType(),
                        r.getStartDate(), r.getEndDate(), r.getNumberOfDays(),
                        r.getReason(), r.getLeaveStatus()});
            }
        }

        // Leave balance and attendance summary for each employee
        summaryModel.setRowCount(0);
        for (Employee emp : Employee.employees) {
            if (chosen != null && !emp.id.equalsIgnoreCase(chosen.id)) {
                continue;
            }
            int present = 0;
            int late = 0;
            int absent = 0;
            int approved = 0;

            for (AttendanceRecord a : manager.getAttendanceRecords()) {
                if (!a.employeeId.equalsIgnoreCase(emp.id)) {
                    continue;
                }
                if (!from.isEmpty() && a.date.compareTo(from) < 0) {
                    continue;
                }
                if (!to.isEmpty() && a.date.compareTo(to) > 0) {
                    continue;
                }
                if (a.status.equals("Present")) {
                    present++;
                } else if (a.status.equals("Late")) {
                    late++;
                } else if (a.status.equals("Absent")) {
                    absent++;
                }
            }

            for (LeaveRequest r : shownRequests) {
                if (r.getEmployeeId().equalsIgnoreCase(emp.id) && r.getLeaveStatus().equals("Approved")) {
                    approved++;
                }
            }

            summaryModel.addRow(new Object[]{emp.id, emp.name, emp.leaveBalance,
                    present, late, absent, approved});
        }

        filterText = (chosen == null ? "All employees" : chosen.id + " - " + chosen.name)
                + ", from " + (from.isEmpty() ? "start" : from)
                + " to " + (to.isEmpty() ? "end" : to);

        displayLeaveCounts();
    }

    // Shows the total number of approved, rejected and pending requests
    private void displayLeaveCounts() {
        int approved = 0;
        int rejected = 0;
        int pending = 0;
        for (LeaveRequest r : shownRequests) {
            if (r.getLeaveStatus().equals("Approved")) {
                approved++;
            } else if (r.getLeaveStatus().equals("Rejected")) {
                rejected++;
            } else {
                pending++;
            }
        }
        approvedLabel.setText("Approved: " + approved);
        rejectedLabel.setText("Rejected: " + rejected);
        pendingLabel.setText("Pending: " + pending);
    }

    // Saves the report to a .csv or .txt file (whatever the file name ends with)
    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("leave_report.csv"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        String name = file.getName().toLowerCase();
        if (!name.endsWith(".csv") && !name.endsWith(".txt")) {
            file = new File(file.getPath() + ".csv");
        }
        boolean csv = file.getName().toLowerCase().endsWith(".csv");

        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(frame, "That file already exists. Overwrite it?");
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            PrintWriter out = new PrintWriter(file);
            out.println("LEAVE AND ATTENDANCE REPORT");
            out.println("Filter: " + filterText);
            out.println(approvedLabel.getText());
            out.println(rejectedLabel.getText());
            out.println(pendingLabel.getText());
            out.println();
            writeTable(out, summaryModel, csv);
            out.println();
            writeTable(out, requestModel, csv);
            out.close();
            JOptionPane.showMessageDialog(frame, "Report saved to:\n" + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Could not save the file.");
        }
    }

    // Writes one table: the header row first (row -1), then every data row
    private void writeTable(PrintWriter out, DefaultTableModel tableModel, boolean csv) {
        for (int row = -1; row < tableModel.getRowCount(); row++) {
            String line = "";
            for (int col = 0; col < tableModel.getColumnCount(); col++) {
                String text;
                if (row == -1) {
                    text = tableModel.getColumnName(col);
                } else {
                    text = String.valueOf(tableModel.getValueAt(row, col));
                }
                if (csv) {
                    text = "\"" + text + "\"";
                }
                if (col > 0) {
                    line = line + (csv ? "," : "\t");
                }
                line = line + text;
            }
            out.println(line);
        }
    }
}
