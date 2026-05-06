import javax.swing.*;

public class SignupUI {

    public SignupUI(String roleType) {

        JFrame frame = new JFrame(roleType + " Signup");

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JTextField cgpaField = new JTextField();
        JTextField skillField = new JTextField();
        JTextField expField = new JTextField();

        JTextField companyField = new JTextField();

        JButton signupBtn = new JButton("Signup");

        // COMMON
        frame.add(new JLabel("Name")).setBounds(30, 20, 100, 25);
        frame.add(nameField).setBounds(120, 20, 150, 25);

        frame.add(new JLabel("Email")).setBounds(30, 50, 100, 25);
        frame.add(emailField).setBounds(120, 50, 150, 25);

        frame.add(new JLabel("Password")).setBounds(30, 80, 100, 25);
        frame.add(passwordField).setBounds(120, 80, 150, 25);

        // STUDENT
        if (roleType.equalsIgnoreCase("student")) {

            frame.add(new JLabel("CGPA")).setBounds(30, 110, 100, 25);
            frame.add(cgpaField).setBounds(120, 110, 150, 25);

            frame.add(new JLabel("Skills (comma separated)")).setBounds(30, 140, 200, 25);
            frame.add(skillField).setBounds(120, 160, 150, 25);

            frame.add(new JLabel("Experience")).setBounds(30, 190, 100, 25);
            frame.add(expField).setBounds(120, 190, 150, 25);

            signupBtn.setBounds(100, 230, 100, 30);
            frame.setSize(350, 330);
        }

        // ADMIN
        else {
            frame.add(new JLabel("Company")).setBounds(30, 110, 100, 25);
            frame.add(companyField).setBounds(120, 110, 150, 25);

            signupBtn.setBounds(100, 160, 100, 30);
            frame.setSize(350, 250);
        }

        frame.add(signupBtn);

        frame.setLayout(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();

        signupBtn.addActionListener(e -> {
            try {

                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String password = new String(passwordField.getPassword());

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "All fields required!");
                    return;
                }

                // STUDENT
                if (roleType.equalsIgnoreCase("student")) {

                    double cgpa = Double.parseDouble(cgpaField.getText());

                    // 🔥 CLEAN + LOWERCASE SKILLS
                    String skill = skillField.getText()
                            .toLowerCase()
                            .replaceAll("\\s+", "");

                    int exp = Integer.parseInt(expField.getText());

                    boolean ok = userDAO.signup(name, email, password);

                    if (!ok) {
                        JOptionPane.showMessageDialog(frame, "User already exists!");
                        return;
                    }

                    studentDAO.createStudentProfile(name, email, cgpa, skill, exp);

                    JOptionPane.showMessageDialog(frame, "Student Signup Successful!");
                }

                // ADMIN
                else {

                    String company = companyField.getText().trim();

                    if (company.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Company required!");
                        return;
                    }

                    boolean ok = userDAO.signupAdmin(name, email, password, company);

                    if (!ok) {
                        JOptionPane.showMessageDialog(frame, "Admin already exists!");
                        return;
                    }

                    JOptionPane.showMessageDialog(frame, "Admin Signup Successful!");
                }

                frame.dispose();
                MainMenu.main(null);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error occurred!");
            }
        });
    }
}