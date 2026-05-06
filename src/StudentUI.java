import javax.swing.*;
import java.util.HashMap;
import java.util.Vector;

public class StudentUI {

    public StudentUI(String email) {

        JFrame frame = new JFrame("Student Dashboard");

        JLabel internshipLabel = new JLabel("Internship:");
        internshipLabel.setBounds(50, 30, 100, 30);

        JComboBox<String> internshipBox = new JComboBox<>();
        internshipBox.setBounds(150, 30, 220, 30);

        JButton allBtn = new JButton("All");
        allBtn.setBounds(380, 30, 80, 30);

        JButton eligibleBtn = new JButton("Eligible");
        eligibleBtn.setBounds(470, 30, 100, 30);

        JButton applyBtn = new JButton("Apply");
        applyBtn.setBounds(50, 80, 100, 30);

        JButton viewBtn = new JButton("View Status");
        viewBtn.setBounds(170, 80, 130, 30);

        JButton withdrawBtn = new JButton("Withdraw");
        withdrawBtn.setBounds(310, 80, 120, 30);

        JButton profileBtn = new JButton("My Profile");
        profileBtn.setBounds(440, 80, 120, 30);

        JButton editProfileBtn = new JButton("Edit Profile");
        editProfileBtn.setBounds(440, 120, 120, 30);
        frame.add(editProfileBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(240, 120, 120, 30);

        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 170, 540, 180);

        frame.add(internshipLabel);
        frame.add(internshipBox);
        frame.add(allBtn);
        frame.add(eligibleBtn);
        frame.add(applyBtn);
        frame.add(viewBtn);
        frame.add(withdrawBtn);
        frame.add(profileBtn);
        frame.add(logoutBtn);
        frame.add(scrollPane);

        frame.setSize(620, 420);
        frame.setLayout(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        HashMap<String, Integer> map = new HashMap<>();

        StudentDAO studentDAO = new StudentDAO();
        InternshipDAO internshipDAO = new InternshipDAO();
        ApplicationDAO appDAO = new ApplicationDAO();

        // 🔴 LOAD ALL INTERNSHIPS
        Runnable loadAll = () -> {
            try {
                internshipBox.removeAllItems();
                map.clear();

                HashMap<String, Integer> data = internshipDAO.getInternships();

                for (String key : data.keySet()) {
                    internshipBox.addItem(key);
                    map.put(key, data.get(key));
                }

                Vector<String> cols = new Vector<>();
                cols.add("Company");
                cols.add("Role");
                cols.add("Min CGPA");
                cols.add("Skill");
                cols.add("Experience");
                cols.add("Status"); // 🔥 NEW

                table.setModel(new javax.swing.table.DefaultTableModel(
                        internshipDAO.getAllInternshipsFull(), cols));

            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        // 🔴 LOAD ELIGIBLE INTERNSHIPS
        Runnable loadEligible = () -> {
            try {
                internshipBox.removeAllItems();
                map.clear();

                int studentId = studentDAO.getOrCreateStudent(email, email);

                HashMap<String, Integer> data = internshipDAO.getEligibleInternships(studentId);

                for (String key : data.keySet()) {
                    internshipBox.addItem(key);
                    map.put(key, data.get(key));
                }

                Vector<String> cols = new Vector<>();
                cols.add("Company");
                cols.add("Role");
                cols.add("Min CGPA");
                cols.add("Skill");
                cols.add("Experience");
                cols.add("Status"); // 🔥 NEW

                table.setModel(new javax.swing.table.DefaultTableModel(
                        internshipDAO.getEligibleInternshipsFull(studentId), cols));

            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        loadAll.run();

        // 🔴 ALL BUTTON
        allBtn.addActionListener(e -> loadAll.run());

        // 🔴 ELIGIBLE BUTTON
        eligibleBtn.addActionListener(e -> loadEligible.run());

        // 🔴 APPLY
        applyBtn.addActionListener(e -> {
            try {
                String selected = (String) internshipBox.getSelectedItem();

                if (selected == null) {
                    JOptionPane.showMessageDialog(frame, "Select internship!");
                    return;
                }

                int internshipId = map.get(selected);
                int studentId = studentDAO.getOrCreateStudent(email, email);

                if (appDAO.alreadyApplied(studentId, internshipId)) {
                    JOptionPane.showMessageDialog(frame, "Already Applied!");
                    return;
                }

                if (!appDAO.isEligible(studentId, internshipId)) {
                    JOptionPane.showMessageDialog(frame, "Not Eligible!");
                    return;
                }

                appDAO.apply(studentId, internshipId);

                JOptionPane.showMessageDialog(frame, "Applied Successfully!");

                loadAll.run();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // 🔴 VIEW STATUS
        viewBtn.addActionListener(e -> {
            try {
                Vector<String> columns = new Vector<>();
                columns.add("Company");
                columns.add("Role");
                columns.add("Status");

                Vector<Vector<Object>> data = appDAO.getStudentApplications(email);

                table.setModel(new javax.swing.table.DefaultTableModel(data, columns));

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // 🔴 WITHDRAW APPLICATION
        withdrawBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(frame, "Select row!");
                    return;
                }

                String company = table.getValueAt(row, 0).toString();
                String role = table.getValueAt(row, 1).toString();

                appDAO.withdrawApplication(email, company, role);

                JOptionPane.showMessageDialog(frame, "Withdrawn!");

                viewBtn.doClick();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // 🔴 PROFILE
        profileBtn.addActionListener(e -> {
            try {
                Vector<Object> p = studentDAO.getStudentProfile(email);

                JOptionPane.showMessageDialog(frame,
                        "Name: " + p.get(0) +
                        "\nCGPA: " + p.get(1) +
                        "\nSkill: " + p.get(2) +
                        "\nExperience: " + p.get(3)
                );

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        editProfileBtn.addActionListener(e -> {
            try {

                Vector<Object> p = studentDAO.getStudentProfile(email);

                JTextField cgpaField = new JTextField(p.get(1).toString());
                JTextField skillField = new JTextField(p.get(2).toString());
                JTextField expField = new JTextField(p.get(3).toString());

                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

                panel.add(new JLabel("CGPA"));
                panel.add(cgpaField);

                panel.add(new JLabel("Skills (comma separated)"));
                panel.add(skillField);

                panel.add(new JLabel("Experience"));
                panel.add(expField);

                int result = JOptionPane.showConfirmDialog(frame, panel, 
                        "Edit Profile", JOptionPane.OK_CANCEL_OPTION);

                if (result == JOptionPane.OK_OPTION) {

                    double cgpa = Double.parseDouble(cgpaField.getText());

                    String skill = skillField.getText()
                            .toLowerCase()
                            .replaceAll("\\s+", "");

                    int exp = Integer.parseInt(expField.getText());

                    studentDAO.updateStudentProfile(email, cgpa, skill, exp);

                    JOptionPane.showMessageDialog(frame, "Profile Updated!");

                    // 🔥 IMPORTANT → REFRESH DATA
                    allBtn.doClick();   // reload all
                    eligibleBtn.doClick(); // 🔴 reload eligible also

                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // 🔴 LOGOUT
        logoutBtn.addActionListener(e -> {
            frame.dispose();
            MainMenu.main(null);
        });
    }
}