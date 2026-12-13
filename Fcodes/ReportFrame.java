import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReportFrame {
    private final LeaveManagement manager = LeaveManagement.shared;
    private final JFrame frame = new JFrame("Leave & Attendance Reports");
    private final JComboBox<String> employeeBox = new JComboBox<>();
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);
    private final JLabel counts = new JLabel("Approved: 0  Rejected: 0  Pending: 0");
    private final DefaultTableModel summary = new DefaultTableModel(
            new String[]{"Employee ID", "Name", "Balance", "Present", "Late", "Absent", "Working Hrs", "OT Hrs", "Incomplete", "Risk Flag", "Approved Leaves"}, 0);
    private final DefaultTableModel requests = new DefaultTableModel(
            new String[]{"ID", "Employee", "Name", "Type", "Start", "End", "Days", "Reason", "Status"}, 0);
    private ArrayList<LeaveRequest> shown = new ArrayList<>();
    private String filterText = "";

    public static void showReport() {
        if (!Session.isAdmin()) {
            JOptionPane.showMessageDialog(null, "Admin only.");
            return;
        }
        new ReportFrame();
    }

    private ReportFrame() {
        frame.setSize(900, 580);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel top = new JPanel();
        employeeBox.addItem("All Employees");
        for (Employee e : Employee.employees) {
            employeeBox.addItem(e.id + " - " + e.name);
        }
        top.add(new JLabel("Employee"));
        top.add(employeeBox);
        top.add(new JLabel("From"));
        top.add(fromField);
        top.add(new JLabel("To"));
        top.add(toField);
        JButton apply = new JButton("Apply");
        JButton reset = new JButton("Reset");
        JButton export = new JButton("Export");
        top.add(apply);
        top.add(reset);
        top.add(export);

        JPanel tables = new JPanel(new java.awt.GridLayout(2, 1, 0, 5));
        tables.add(new JScrollPane(new JTable(summary)));
        tables.add(new JScrollPane(new JTable(requests)));

        JButton back = new JButton("Back");
        JPanel bottom = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        bottom.add(counts);
        bottom.add(back);

        frame.setLayout(new java.awt.BorderLayout(5, 5));
        frame.add(top, java.awt.BorderLayout.NORTH);
        frame.add(tables, java.awt.BorderLayout.CENTER);
        frame.add(bottom, java.awt.BorderLayout.SOUTH);

        apply.addActionListener(e -> applyFilter());
        reset.addActionListener(e -> {
            employeeBox.setSelectedIndex(0);
            fromField.setText("");
            toField.setText("");
            applyFilter();
        });
        export.addActionListener(e -> exportReport());
        back.addActionListener(e -> {
            frame.dispose();
            MainMenu.showMenu();
        });

        applyFilter();
        frame.setVisible(true);
    }

    private void applyFilter() {
        try {
        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        if (!validDates(from, to)) {
            return;
        }

        Employee chosen = employeeBox.getSelectedIndex() > 0
                ? Employee.employees.get(employeeBox.getSelectedIndex() - 1) : null;
        shown = new ArrayList<>();
        requests.setRowCount(0);

        for (LeaveRequest r : manager.getLeaveRequests()) {
            boolean selected = chosen == null
                    || r.getEmployeeId().equalsIgnoreCase(chosen.id);
            boolean inRange = (to.isEmpty() || r.getStartDate().compareTo(to) <= 0)
                    && (from.isEmpty() || r.getEndDate().compareTo(from) >= 0);
            if (selected && inRange) {
                shown.add(r);
                requests.addRow(new Object[]{
                        r.getRequestId(), r.getEmployeeId(),
                        manager.getEmployeeName(r.getEmployeeId()), r.getLeaveType(),
                        r.getStartDate(), r.getEndDate(), r.getNumberOfDays(),
                        r.getReason(), r.getLeaveStatus()
                });
            }
        }

        summary.setRowCount(0);
        for (Employee emp : Employee.employees) {
            if (chosen != null && !emp.id.equalsIgnoreCase(chosen.id)) {
                continue;
            }
            int present = 0, late = 0, absent = 0, approved = 0;
            int workingMinutes = 0, overtimeMinutes = 0, incomplete = 0;
            int allLate = 0, allAbsent = 0;
            for (AttendanceRecord a : manager.getAttendanceRecords()) {
                if (a.employeeId.equalsIgnoreCase(emp.id)) {
                    if (a.status.equals("Absent")) allAbsent++;
                    if (a.status.equals("Late") || manager.isTardy(a)) allLate++;
                    if ((!from.isEmpty() && a.date.compareTo(from) < 0)
                            || (!to.isEmpty() && a.date.compareTo(to) > 0)) {
                        continue;
                    }
                    if (a.status.equals("Present")) present++;
                    else if (a.status.equals("Late")) late++;
                    else if (a.status.equals("Absent")) absent++;
                    workingMinutes += manager.getWorkingMinutes(a);
                    overtimeMinutes += manager.getOvertimeMinutes(a);
                    if (manager.isIncomplete(a)) incomplete++;
                }
            }
            for (LeaveRequest r : shown) {
                if (r.getEmployeeId().equalsIgnoreCase(emp.id)
                        && r.getLeaveStatus().equals("Approved")) {
                    approved++;
                }
            }
            String risk = allAbsent >= 3 || allLate >= 3 ? "Frequent absence/tardiness" : "";
            summary.addRow(new Object[]{
                    emp.id, emp.name, emp.leaveBalance, present, late, absent,
                    String.format("%.2f", workingMinutes / 60.0),
                    String.format("%.2f", overtimeMinutes / 60.0),
                    incomplete, risk, approved
            });
        }

        filterText = (chosen == null ? "All employees" : chosen.id + " - " + chosen.name)
                + ", from " + (from.isEmpty() ? "start" : from)
                + " to " + (to.isEmpty() ? "end" : to);
        displayCounts();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(frame, "Could not create the report view. Please check the selected employee and dates.",
                "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validDates(String from, String to) {
        if (!from.isEmpty() && !LeaveRequest.isValidDate(from)) {
            JOptionPane.showMessageDialog(frame, "The 'From' date must be yyyy-MM-dd.");
            return false;
        }
        if (!to.isEmpty() && !LeaveRequest.isValidDate(to)) {
            JOptionPane.showMessageDialog(frame, "The 'To' date must be yyyy-MM-dd.");
            return false;
        }
        if (!from.isEmpty() && !to.isEmpty() && to.compareTo(from) < 0) {
            JOptionPane.showMessageDialog(frame, "The 'To' date cannot be before the 'From' date.");
            return false;
        }
        return true;
    }

    private void displayCounts() {
        int approved = 0, rejected = 0, pending = 0;
        for (LeaveRequest r : shown) {
            if (r.getLeaveStatus().equals("Approved")) approved++;
            else if (r.getLeaveStatus().equals("Rejected")) rejected++;
            else pending++;
        }
        counts.setText("Approved: " + approved + "  Rejected: " + rejected
                + "  Pending: " + pending);
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("leave_report.csv"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        String lower = file.getName().toLowerCase();
        if (!lower.endsWith(".csv") && !lower.endsWith(".txt")) {
            file = new File(file.getPath() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(frame,
                "That file already exists. Overwrite it?")
                != JOptionPane.YES_OPTION) {
            return;
        }
        boolean csv = file.getName().toLowerCase().endsWith(".csv");
        try (PrintWriter out = new PrintWriter(file)) {
            out.println("LEAVE AND ATTENDANCE REPORT");
            out.println("Filter: " + filterText);
            out.println(counts.getText());
            out.println();
            writeTable(out, summary, csv);
            out.println();
            writeTable(out, requests, csv);
            if (out.checkError()) {
                throw new IOException("The report could not be completely written.");
            }
            JOptionPane.showMessageDialog(frame,
                    "Report saved to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not save the report: " + ex.getMessage(),
                "File Export Error", JOptionPane.ERROR_MESSAGE);
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(frame, "The application does not have permission to write to that location.",
                "File Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeTable(PrintWriter out, DefaultTableModel model, boolean csv) {
        for (int row = -1; row < model.getRowCount(); row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < model.getColumnCount(); col++) {
                String value = row == -1 ? model.getColumnName(col)
                        : String.valueOf(model.getValueAt(row, col));
                if (csv) value = "\"" + value.replace("\"", "\"\"") + "\"";
                if (col > 0) line.append(csv ? "," : "\t");
                line.append(value);
            }
            out.println(line);
        }
    }
}
