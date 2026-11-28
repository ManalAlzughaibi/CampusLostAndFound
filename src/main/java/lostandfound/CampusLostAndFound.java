package lostandfound;

import java.sql.SQLException;
import java.io.IOException;

public class CampusLostAndFound {

    public static void main(String[] args) {

        try {

            DatabaseInitializer.initialize();

            System.out.println(
                    "Database initialized successfully!");

            System.out.println(
                    "Campus Lost and Found System is ready!");

        } catch (SQLException | IOException e) {

            System.out.println(
                    "Database error: " + e.getMessage());
        }
    }
}