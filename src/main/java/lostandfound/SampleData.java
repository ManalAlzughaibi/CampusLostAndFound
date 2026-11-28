package lostandfound;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SampleData {

    public static void insertStudents() throws SQLException {

        String sql = "INSERT OR IGNORE INTO students "
                + "(name, email, password_hash, role) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            addUser(stmt, "Sara", "sara@example.com",
                    "Student123", "Student");

            addUser(stmt, "Nora", "nora@example.com",
                    "Student123", "Student");

            addUser(stmt, "Admin", "admin@example.com",
                    "Admin123", "Admin");
        }
    }

    private static void addUser(
            PreparedStatement stmt,
            String name,
            String email,
            String password,
            String role) throws SQLException {

        stmt.setString(1, name);
        stmt.setString(2, email);
        stmt.setString(3, PasswordUtils.hashPassword(password));
        stmt.setString(4, role);

        stmt.executeUpdate();
    }
    public static void insertItems() throws SQLException {

    String sql = "INSERT OR IGNORE INTO items "
            + "(item_id, student_id, category_id, item_name, "
            + "description, private_details, location, "
            + "report_date, report_type, status) "
            + "VALUES (?, "
            + "(SELECT student_id FROM students WHERE email = ?), "
            + "(SELECT category_id FROM item_categories "
            + "WHERE category_name = ?), "
            + "?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        addItem(stmt, 1, "sara@example.com",
                "Electronics", "iPhone",
                "Black iPhone",
                "Scratch near the camera",
                "Library", "2026-11-24",
                "Found", "Open");

        addItem(stmt, 2, "nora@example.com",
                "Books", "Java Book",
                "Java programming textbook",
                "Name written on first page",
                "Classroom", "2026-11-25",
                "Lost", "Open");

        addItem(stmt, 3, "sara@example.com",
                "Keys", "Car Keys",
                "Car keys with keychain",
                "Blue star keychain",
                "Parking", "2026-11-26",
                "Found", "Open");

        addItem(stmt, 4, "nora@example.com",
                "Cards", "Student Card",
                "University student card",
                "Demo card number 10001",
                "Cafeteria", "2026-11-27",
                "Found", "Open");

        addItem(stmt, 5, "sara@example.com",
                "Bags", "Black Bag",
                "Black backpack",
                "Small red notebook inside",
                "Main Hall", "2026-11-28",
                "Lost", "Open");
    }
}

private static void addItem(
        PreparedStatement stmt,
        int id,
        String email,
        String category,
        String name,
        String description,
        String privateDetails,
        String location,
        String date,
        String type,
        String status) throws SQLException {

    stmt.setInt(1, id);
    stmt.setString(2, email);
    stmt.setString(3, category);
    stmt.setString(4, name);
    stmt.setString(5, description);
    stmt.setString(6, privateDetails);
    stmt.setString(7, location);
    stmt.setString(8, date);
    stmt.setString(9, type);
    stmt.setString(10, status);

    stmt.executeUpdate();
}
public static void insertClaims() throws SQLException {

    String sql = "INSERT OR IGNORE INTO claims "
            + "(claim_id, student_id, item_id, "
            + "claim_details, claim_date, status) "
            + "VALUES (?, "
            + "(SELECT student_id FROM students WHERE email = ?), "
            + "?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        addClaim(stmt, 1, "nora@example.com", 1,
                "My phone has a scratch near the camera",
                "2026-11-28", "Pending");

        addClaim(stmt, 2, "nora@example.com", 3,
                "I lost my car keys in the parking area",
                "2026-11-28", "Rejected");

        addClaim(stmt, 3, "sara@example.com", 4,
                "My student card number is 10001",
                "2026-11-28", "Approved");
    }
}

private static void addClaim(
        PreparedStatement stmt,
        int id,
        String email,
        int itemId,
        String details,
        String date,
        String status) throws SQLException {

    stmt.setInt(1, id);
    stmt.setString(2, email);
    stmt.setInt(3, itemId);
    stmt.setString(4, details);
    stmt.setString(5, date);
    stmt.setString(6, status);

    stmt.executeUpdate();
}
}