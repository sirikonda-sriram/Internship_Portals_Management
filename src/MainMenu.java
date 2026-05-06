import javax.swing.*;

public class MainMenu {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Internship Portal");

        JButton studentBtn = new JButton("Student");
        studentBtn.setBounds(100, 50, 200, 40);

        JButton adminBtn = new JButton("Admin");
        adminBtn.setBounds(100, 120, 200, 40);

        frame.add(studentBtn);
        frame.add(adminBtn);

        frame.setSize(400, 250);
        frame.setLayout(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        studentBtn.addActionListener(e -> {
            frame.dispose();
            new LoginUI("student");
        });

        adminBtn.addActionListener(e -> {
            frame.dispose();
            new LoginUI("admin");
        });
    }
}