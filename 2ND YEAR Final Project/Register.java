import javax.swing.*;

public class Register {
    public static void showRegister() {
        JFrame frame = new JFrame("Create Account");
        frame.setSize(400, 350);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("CREATE ACCOUNT");
        title.setBounds(125, 30, 200, 30);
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

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(140, 180, 200, 30);
        frame.add(registerButton);

        JButton backButton = new JButton("Back to Sign In");
        backButton.setBounds(140, 220, 200, 30);
        frame.add(backButton);

        registerButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields!");
            } else if (Account.usernames.contains(username)) {
                JOptionPane.showMessageDialog(frame, "Username already exists!");
            } else {
                Account.usernames.add(username);
                Account.passwords.add(password);
                JOptionPane.showMessageDialog(frame, "Account Created Successfully!");
                frame.dispose();
                Login.showLogin();
            }
        });

        backButton.addActionListener(e -> {
            frame.dispose();
            Login.showLogin();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
