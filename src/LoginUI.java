import javax.swing.*;

public class LoginUI {

    public LoginUI(String selectedRole) {

        JFrame frame = new JFrame(selectedRole + " Login");

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 30, 100, 30);

        JTextField emailField = new JTextField();
        emailField.setBounds(150, 30, 150, 30);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 70, 100, 30);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(150, 70, 150, 30);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(50, 120, 100, 30);

        JButton signupBtn = new JButton("Signup");
        signupBtn.setBounds(170, 120, 100, 30);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(110, 160, 100, 30);

        frame.add(emailLabel);
        frame.add(emailField);
        frame.add(passLabel);
        frame.add(passField);
        frame.add(loginBtn);
        frame.add(signupBtn);
        frame.add(backBtn);

        frame.setSize(350, 260);
        frame.setLayout(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UserDAO userDAO = new UserDAO();

        // LOGIN LOGIC
        loginBtn.addActionListener(e -> {
            try {
                String email = emailField.getText().trim();
                String password = new String(passField.getPassword());

                if (email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "All fields required!");
                    return;
                }

                String userRole = userDAO.login(email, password);

                if (userRole == null) {
                    JOptionPane.showMessageDialog(frame, "Invalid credentials!");
                    return;
                }

                // 🔴 ROLE CHECK (Student/Admin selection)
                if (selectedRole.equalsIgnoreCase("student") && !userRole.equalsIgnoreCase("student")) {
                    JOptionPane.showMessageDialog(frame, "You are not a Student!");
                    return;
                }

                if (selectedRole.equalsIgnoreCase("admin") &&
                        !(userRole.equalsIgnoreCase("super_admin") || userRole.equalsIgnoreCase("company_admin"))) {
                    JOptionPane.showMessageDialog(frame, "You are not an Admin!");
                    return;
                }

                frame.dispose();

                // 🔴 OPEN DASHBOARD
                if (userRole.equalsIgnoreCase("student")) {
                    new StudentUI(email);
                } else {
                    // admin side (both super & company admin)
                    String company = userDAO.getCompany(email);
                    new AdminUI(email, userRole, company);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error occurred!");
            }
        });

        // SIGNUP
       signupBtn.addActionListener(e -> {
            frame.dispose();
            new SignupUI(selectedRole);   // pass role
        });

        // BACK
        backBtn.addActionListener(e -> {
            frame.dispose();
            MainMenu.main(null);
        });
    }
}