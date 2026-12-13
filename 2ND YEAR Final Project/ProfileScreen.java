import javax.swing.*;

public class ProfileScreen {
    public static void showProfile() {
        Employee emp = LeaveManagement.shared.findEmployee(Session.getEmployeeId());
        JFrame frame = new JFrame("My Profile"); 
        frame.setSize(430, 400); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setLayout(null);
        JLabel title = new JLabel("MY PROFILE"); 
        title.setBounds(155, 25, 150, 25); 
        frame.add(title);
        if (emp == null) { 
            JLabel missing = new JLabel("Employee profile not found."); 
            missing.setBounds(90, 100, 250, 25); 
            frame.add(missing); 
        }
        else {
            String[] info = {"Employee ID: " + emp.id, "Full Name: " + emp.name, 
            "Job Position: " + emp.jobTitle, "Phone: " + emp.phone, "Email: " + emp.email};
            for (int i = 0; i < info.length; i++) { 
                JLabel label = new JLabel(info[i]); 
                label.setBounds(55, 75 + i * 40, 330, 25); 
                frame.add(label); 
            }
        }
        JButton back = new JButton("Back to Main Menu"); 
        back.setBounds(110, 285, 200, 30); 
        frame.add(back);
        back.addActionListener(e -> { 
            frame.dispose(); 
            MainMenu.showMenu(); 
        });
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}
