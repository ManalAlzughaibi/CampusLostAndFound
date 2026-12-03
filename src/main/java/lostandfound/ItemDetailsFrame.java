package lostandfound;

import javax.swing.*;
import java.awt.*;

public class ItemDetailsFrame extends JFrame {

public ItemDetailsFrame(int studentId, Object[] item) {

    setTitle("Item Details");
    setSize(500, 450);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel panel = new JPanel(new BorderLayout(10, 10));

    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    );

    JLabel title = new JLabel(
        "Item Details", SwingConstants.CENTER
    );

    title.setFont(new Font("Arial", Font.BOLD, 24));

    JTextArea details = new JTextArea();

    details.setEditable(false);
    details.setLineWrap(true);
    details.setWrapStyleWord(true);
    details.setFont(new Font("Arial", Font.PLAIN, 16));

    details.setText(
        "Item ID: " + item[0] + "\n\n" +
        "Item Name: " + item[1] + "\n\n" +
        "Category: " + item[2] + "\n\n" +
        "Location: " + item[3] + "\n\n" +
        "Date: " + item[4] + "\n\n" +
        "Report Type: " + item[5] + "\n\n" +
        "Status: " + item[6] + "\n\n" +
        "Description: " + item[7]
    );

    JButton closeButton = new JButton("Close");

    closeButton.addActionListener(e -> dispose());

    panel.add(title, BorderLayout.NORTH);
    panel.add(new JScrollPane(details), BorderLayout.CENTER);
    panel.add(closeButton, BorderLayout.SOUTH);

    add(panel);
}
}
