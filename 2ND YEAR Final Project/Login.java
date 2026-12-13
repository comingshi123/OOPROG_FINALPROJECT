import javax.swing.*;

public class MainMenu {
    public static void showMenu() {
        JFrame frame = new JFrame("Employee Management System");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("EMPLOYEE MANAGEMENT SYSTEM");
        title.setBounds(110, 30, 300, 30);
        frame.add(title);

        JLabel subtitle = new JLabel("MAIN MENU");
        subtitle.setBounds(210, 70, 100, 25);
        frame.add(subtitle);

        JButton employeeButton = new JButton("Employee Records");
        employeeButton.setBounds(140, 120, 220, 35);
        frame.add(employeeButton);

        JButton attendanceButton = new JButton("Attendance");
        attendanceButton.setBounds(140, 165, 220, 35);
        frame.add(attendanceButton);

        JButton leaveButton = new JButton("Leave Requests");
        leaveButton.setBounds(140, 210, 220, 35);
        frame.add(leaveButton);

        JButton reportButton = new JButton("Reports");
        reportButton.setBounds(140, 255, 220, 35);
        frame.add(reportButton);

        JButton logoutButton = new JButton("Log Out");
        logoutButton.setBounds(140, 305, 220, 30);
        frame.add(logoutButton);

        logoutButton.addActionListener(e -> {
            Session.currentUser = "";
            frame.dispose();
            Login.showLogin();
        });

        employeeButton.addActionListener(e -> {
            frame.dispose();
            EmployeeRecords.showEmployeeRecords();
        });

        attendanceButton.addActionListener(e -> {
            if (Employee.employees.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Add employees in Employee Records first.");
                return;
            }
            frame.dispose();
            AttendanceScreen.showAttendance();
        });

        leaveButton.addActionListener(e -> {
            if (Employee.employees.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Add employees in Employee Records first.");
                return;
            }
            frame.dispose();
            LeaveManagementGUI.showLeaveScreen();
        });

        reportButton.addActionListener(e -> {
            if (!Session.isAdmin()) {
                JOptionPane.showMessageDialog(frame,
                    "Only the administrator account (username: admin) can open reports.");
                return;
            }
            frame.dispose();
            ReportFrame.showReport();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
