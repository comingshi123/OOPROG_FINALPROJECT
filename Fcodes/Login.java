import javax.swing.*;

public class Login {
    public static void showLogin() {
        JFrame frame = new JFrame("Employee Management System");
        frame.setSize(400, 350);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        JLabel title = new JLabel("EMPLOYEE MANAGEMENT SYSTEM"); 
        title.setBounds(55, 30, 300, 30); 
        frame.add(title);
        JLabel userLabel = new JLabel("Username:"); 
        userLabel.setBounds(50, 90, 100, 25); 
        frame.add(userLabel);
        JTextField userField = new JTextField(); 
        userField.setBounds(140, 90, 200, 25); 
        frame.add(userField);
        JLabel passLabel = new JLabel("Password:"); 
        passLabel.setBounds(50, 130, 100, 25); 
        frame.add(passLabel);
        JPasswordField passField = new JPasswordField(); 
        passField.setBounds(140, 130, 200, 25); 
        frame.add(passField);
        JButton loginButton = new JButton("Sign In"); 
        loginButton.setBounds(140, 180, 200, 30); 
        frame.add(loginButton);
        JButton createButton = new JButton("Create Account"); 
        createButton.setBounds(140, 220, 200, 30); 
        frame.add(createButton);

        loginButton.addActionListener(e -> {
            try {
                String username = userField.getText().trim();
                String password = new String(passField.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Enter your username and password.");
                    return;
                }

                int index = Account.usernames.indexOf(username);
                if (index == -1) {
                    JOptionPane.showMessageDialog(frame, "Account does not exist!");
                    return;
                }
                if (index >= Account.passwords.size() || !Account.passwords.get(index).equals(password)) {
                    JOptionPane.showMessageDialog(frame, "Incorrect Password!");
                    return;
                }

                Session.currentUser = username;
                JOptionPane.showMessageDialog(frame, "Login Successful!");
                frame.dispose();
                MainMenu.showMenu();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Unable to log in right now. Please check the account information and try again.");
            }
        });
        createButton.addActionListener(e -> { frame.dispose(); 
            Register.showRegister(); 
        });
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}
