package lostandfound;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class DatabaseInitializer {

    public static void initialize()
            throws SQLException, IOException {

        String sql = Files.readString(
                Path.of("database.sql"));

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            for (String command : sql.split(";")) {

                if (!command.trim().isEmpty()) {

                    stmt.execute(command.trim());
                }
            }
        }
    }
}