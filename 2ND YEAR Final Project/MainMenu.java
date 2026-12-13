import javax.swing.*;

public class MainMenu {
    public static void showMenu() {
        if (Session.currentUser.isEmpty()) { 
            Login.showLogin(); 
            return; 
        }
        JFrame frame = new JFrame("Employee Management System");
        frame.setSize(500, 430); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setLayout(null);
        JLabel title = new JLabel("EMPLOYEE MANAGEMENT SYSTEM"); 
        title.setBounds(110, 25, 300, 30); 
        frame.add(title);
        JLabel subtitle = new JLabel("Welcome, " + Session.currentUser + " (" + Account.getRole(Session.currentUser) + ")"); 
        subtitle.setBounds(150, 60, 250, 25); 
        frame.add(subtitle);
        JButton employeeButton = new JButton("Employee Records"); 
        employeeButton.setBounds(140, 105, 220, 35); 
        frame.add(employeeButton);
        JButton profileButton = new JButton("My Profile"); 
        profileButton.setBounds(140, 150, 220, 35); 
        frame.add(profileButton);
        JButton attendanceButton = new JButton("Attendance"); 
        attendanceButton.setBounds(140, 195, 220, 35); 
        frame.add(attendanceButton);
        JButton leaveButton = new JButton("Leave Requests"); 
        leaveButton.setBounds(140, 240, 220, 35); 
        frame.add(leaveButton);
        JButton reportButton = new JButton("Reports"); 
        reportButton.setBounds(140, 285, 220, 35); 
        frame.add(reportButton);
        employeeButton.setVisible(Session.isAdmin()); 
        reportButton.setVisible(Session.isAdmin());
        logoutButton(frame);
        employeeButton.addActionListener(e -> { 
            if (!Session.isAdmin()) 
                return; 
                frame.dispose(); 
                EmployeeRecords.showEmployeeRecords(); 
        });
        profileButton.addActionListener(e -> { 
            frame.dispose(); 
            ProfileScreen.showProfile(); 
        });
        attendanceButton.addActionListener(e -> { 
            frame.dispose(); 
            AttendanceScreen.showAttendance(); 
        });
        leaveButton.addActionListener(e -> { 
            frame.dispose(); 
            LeaveManagementGUI.showLeaveScreen(); 
        });
        reportButton.addActionListener(e -> { 
            if (!Session.isAdmin()) { 
                JOptionPane.showMessageDialog(frame, "Admin only."); 
                return; 
            } 
            frame.dispose(); 
            ReportFrame.showReport(); 
        });
        frame.setLocationRelativeTo(null); 
        frame.setVisible(true);
    }
    private static void logoutButton(JFrame frame) {
        JButton logout = new JButton("Log Out"); 
        logout.setBounds(140, 340, 220, 30); 
        frame.add(logout);
        logout.addActionListener(e -> { 
            Session.currentUser = ""; 
            frame.dispose(); 
            Login.showLogin(); 
        });
    }
}
