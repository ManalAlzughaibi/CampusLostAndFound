package lostandfound;

import javax.swing.*;
import java.sql.SQLException;
import java.io.IOException;

public class CampusLostAndFound {

    public static void main(String[] args) {

        try {

            DatabaseInitializer.initialize();

            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });

        } catch (SQLException | IOException ex) {

            JOptionPane.showMessageDialog(null,
                    "Unable to initialize the database.");
        }
    }
}