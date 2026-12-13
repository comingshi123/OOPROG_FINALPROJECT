import javax.swing.*;

public class Register {
    public static void showRegister() {
        showRegisterForm();
    }

    private static void showRegisterForm() {
        JFrame frame = new JFrame("Create Account");
        frame.setSize(470, 570);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        String[] labels = {"Employee ID:", "Full Name:", "Job Position:", "Phone:", "Email:", "Username:", "Password:"};
        JTextField[] fields = new JTextField[7];
        JLabel title = new JLabel("CREATE ACCOUNT"); title.setBounds(165, 20, 200, 30); 
        frame.add(title);
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]); 
            label.setBounds(45, 65 + i * 45, 110, 25); 
            frame.add(label);
            fields[i] = i == 6 ? new JPasswordField() : new JTextField();
            fields[i].setBounds(160, 65 + i * 45, 240, 25); 
            frame.add(fields[i]);
        }
        JLabel roleLabel = new JLabel("Account Type:"); 
        roleLabel.setBounds(45, 390, 110, 25); 
        frame.add(roleLabel);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"EMPLOYEE", "ADMIN"}); 
        roleBox.setBounds(160, 390, 240, 25); 
        frame.add(roleBox);
        JButton registerButton = new JButton("Register"); 
        registerButton.setBounds(160, 435, 110, 30); 
        frame.add(registerButton);
        JButton backButton = new JButton("Back to Sign In"); 
        backButton.setBounds(275, 435, 125, 30); 
        frame.add(backButton);

        registerButton.addActionListener(e -> {
            String id = fields[0].getText().trim(), name = fields[1].getText().trim();
            String job = fields[2].getText().trim(), phone = fields[3].getText().trim();
            String email = fields[4].getText().trim(), username = fields[5].getText().trim();
            String password = new String(((JPasswordField) fields[6]).getPassword());
            String role = (String) roleBox.getSelectedItem();
            if (id.isEmpty() || name.isEmpty() || job.isEmpty() || phone.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields."); 
                return;
            }
            if (Account.usernames.contains(username)) { 
                JOptionPane.showMessageDialog(frame, "Username already exists."); 
                return; 
            }
            if (role.equals("ADMIN") && !username.toLowerCase().contains("admin")) {
                JOptionPane.showMessageDialog(frame, "Admin username must contain 'admin'."); 
                return;
            }
            if (role.equals("EMPLOYEE") && username.toLowerCase().contains("admin")) {
                JOptionPane.showMessageDialog(frame, "Please choose a different username for an employee account.");
                return;
            }
            for (Employee emp : Employee.employees) {
                if (emp.id.equalsIgnoreCase(id)) { 
                    JOptionPane.showMessageDialog(frame, "Employee ID already exists."); 
                    return; 
                }
            }
            Employee.employees.add(new Employee(id, name, job, phone, email));
            Account.usernames.add(username); 
            Account.passwords.add(password);
            Account.roles.add(role); 
            Account.employeeIds.add(id);
            JOptionPane.showMessageDialog(frame, "Account created successfully!");
            frame.dispose(); 
            Login.showLogin();
        });
        backButton.addActionListener(e -> { 
            frame.dispose(); 
            Login.showLogin(); 
        });
        frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
}
