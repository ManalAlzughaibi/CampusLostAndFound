package lostandfound;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JFrame {

private final int studentId;

public StudentDashboard(int studentId) {

    this.studentId = studentId;

    setTitle("Campus Lost and Found");
    setSize(600, 350);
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

    JButton searchButton = new JButton("Search and Filter Items");
    JButton closeButton = new JButton("Close");

    JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 15));

    buttonPanel.add(searchButton);
    buttonPanel.add(closeButton);

    mainPanel.add(title, BorderLayout.NORTH);
    mainPanel.add(welcome, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);

    
    searchButton.addActionListener(e -> {
        new SearchItemsFrame(studentId).setVisible(true);
    });

    closeButton.addActionListener(e -> dispose());
}

}
