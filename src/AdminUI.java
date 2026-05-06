import javax.swing.*;
import java.util.Vector;

public class AdminUI {

    public AdminUI(String email, String role, String company) {

        JFrame frame = new JFrame("Admin Dashboard");

        boolean isSuperAdmin = role.equalsIgnoreCase("super_admin");

        JTextField companyField = new JTextField();
        companyField.setBounds(150, 30, 150, 30);

        if (!isSuperAdmin) {
            companyField.setText(company);
            companyField.setEditable(false);
        }

        JTextField roleField = new JTextField();
        roleField.setBounds(150, 70, 150, 30);

        JTextField cgpaField = new JTextField();
        cgpaField.setBounds(150, 110, 150, 30);

        JTextField skillField = new JTextField();
        skillField.setBounds(150, 150, 150, 30);

        JTextField expField = new JTextField();
        expField.setBounds(150, 190, 150, 30);

        JButton addBtn = new JButton("Add Internship");
        addBtn.setBounds(50, 230, 150, 30);

        JButton viewInternBtn = new JButton("My Internships");
        viewInternBtn.setBounds(210, 230, 170, 30);

        JButton viewAppBtn = new JButton("View Applications");
        viewAppBtn.setBounds(50, 270, 170, 30);

        JButton acceptBtn = new JButton("Accept");
        acceptBtn.setBounds(230, 270, 100, 30);

        JButton rejectBtn = new JButton("Reject");
        rejectBtn.setBounds(340, 270, 100, 30);

        JButton withdrawBtn = new JButton("Withdraw Internship");
        withdrawBtn.setBounds(120, 310, 200, 30);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(180, 350, 120, 30);

        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 400, 440, 150);

        frame.add(new JLabel("Company")).setBounds(50, 30, 100, 30);
        frame.add(companyField);

        frame.add(new JLabel("Role")).setBounds(50, 70, 100, 30);
        frame.add(roleField);

        frame.add(new JLabel("Min CGPA")).setBounds(50, 110, 100, 30);
        frame.add(cgpaField);

        frame.add(new JLabel("Skills")).setBounds(50, 150, 100, 30);
        frame.add(skillField);

        frame.add(new JLabel("Experience")).setBounds(50, 190, 100, 30);
        frame.add(expField);

        frame.add(addBtn);
        frame.add(viewInternBtn);
        frame.add(viewAppBtn);
        frame.add(acceptBtn);
        frame.add(rejectBtn);
        frame.add(withdrawBtn);
        frame.add(logoutBtn);
        frame.add(scrollPane);

        frame.setSize(520, 620);
        frame.setLayout(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        InternshipDAO internshipDAO = new InternshipDAO();
        ApplicationDAO appDAO = new ApplicationDAO();

        // ADD INTERNSHIP
        addBtn.addActionListener(e -> {
            try {

                String skills = skillField.getText()
                        .toLowerCase()
                        .replaceAll("\\s+", "");

                internshipDAO.addInternship(
                        companyField.getText(),
                        roleField.getText(),
                        Double.parseDouble(cgpaField.getText()),
                        skills,
                        Integer.parseInt(expField.getText()),
                        email
                );

                JOptionPane.showMessageDialog(frame, "Internship Added!");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // VIEW INTERNSHIPS
        viewInternBtn.addActionListener(e -> {
            try {
                Vector<String> cols = new Vector<>();
                cols.add("Company");
                cols.add("Role");
                cols.add("CGPA");
                cols.add("Skill");
                cols.add("Exp");
                cols.add("Status");

                Vector<Vector<Object>> data;

                if (isSuperAdmin) {
                    data = internshipDAO.getAllInternshipsFull();
                } else {
                    data = internshipDAO.getCompanyInternships(email);
                }

                table.setModel(new javax.swing.table.DefaultTableModel(data, cols));

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // VIEW APPLICATIONS
        viewAppBtn.addActionListener(e -> {
            try {
                Vector<String> cols = new Vector<>();
                cols.add("Name");
                cols.add("Email");
                cols.add("Company");
                cols.add("Role");
                cols.add("Status");

                Vector<Vector<Object>> data;

                if (isSuperAdmin) {
                    data = appDAO.getApplications();
                } else {
                    data = appDAO.getApplicationsByCompany(email);
                }

                table.setModel(new javax.swing.table.DefaultTableModel(data, cols));

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ACCEPT
        acceptBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row == -1) return;

                appDAO.updateStatus(
                        table.getValueAt(row, 1).toString(),
                        table.getValueAt(row, 2).toString(),
                        table.getValueAt(row, 3).toString(),
                        "ACCEPTED"
                );

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // REJECT
        rejectBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row == -1) return;

                appDAO.updateStatus(
                        table.getValueAt(row, 1).toString(),
                        table.getValueAt(row, 2).toString(),
                        table.getValueAt(row, 3).toString(),
                        "REJECTED"
                );

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // WITHDRAW
        withdrawBtn.addActionListener(e -> {
            try {

                int row = table.getSelectedRow();
                if (row == -1) return;

                internshipDAO.withdrawInternship(
                        table.getValueAt(row, 0).toString(),
                        table.getValueAt(row, 1).toString(),
                        email
                );

                JOptionPane.showMessageDialog(frame, "Withdrawn!");

                viewInternBtn.doClick();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            MainMenu.main(null);
        });
    }
}