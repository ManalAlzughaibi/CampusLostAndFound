package lostandfound;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JFrame {

    private final int studentId;

    public StudentDashboard(int studentId) {

        this.studentId = studentId;

        setTitle("Campus Lost and Found");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel(
                "Student Dashboard", SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel welcome = new JLabel(
                "Welcome to Campus Lost and Found",
                SwingConstants.CENTER);

        JButton reportButton = new JButton("Report Lost or Found Item");
        JButton searchButton = new JButton("Search and Filter Items");
        JButton myClaimsButton = new JButton("My Claims");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 12));

        buttonPanel.add(reportButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(myClaimsButton);
        buttonPanel.add(closeButton);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(welcome, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        reportButton.addActionListener(e -> {
            new ReportItemFrame(studentId).setVisible(true);
        });

        searchButton.addActionListener(e -> {
            new SearchItemsFrame(studentId).setVisible(true);
        });

        myClaimsButton.addActionListener(e -> {
            new MyClaimsFrame(studentId).setVisible(true);
        });

        closeButton.addActionListener(e -> dispose());
    }
}