package lostandfound;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseTest {

    public static void testDatabase() throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String[] tables = {
                "students",
                "item_categories",
                "items",
                "claims"
            };

            System.out.println("\n--- Database Test ---");

            for (String table : tables) {

                try (ResultSet rs = stmt.executeQuery(
                        "SELECT COUNT(*) FROM " + table)) {

                    if (rs.next()) {
                        System.out.println(
                                table + ": "
                                + rs.getInt(1) + " records");
                    }
                }
            }

            System.out.println("\n--- Constraint Tests ---");

            conn.setAutoCommit(false);

            try {

                testConstraint(stmt, "Foreign Key",
                        "INSERT INTO claims "
                        + "(student_id, item_id, claim_details, "
                        + "claim_date, status) "
                        + "VALUES "
                        + "((SELECT student_id FROM students "
                        + "WHERE email = 'nora@example.com'), "
                        + "999999, 'Test', '2026-11-28', 'Pending')",
                        "SQLITE_CONSTRAINT_FOREIGNKEY");

                testConstraint(stmt, "Duplicate Pending Claim",
                        "INSERT INTO claims "
                        + "(student_id, item_id, claim_details, "
                        + "claim_date, status) "
                        + "VALUES "
                        + "((SELECT student_id FROM students "
                        + "WHERE email = 'nora@example.com'), "
                        + "1, 'Test', '2026-11-28', 'Pending')",
                        "SQLITE_CONSTRAINT_UNIQUE");

            } finally {
                conn.rollback();
                conn.setAutoCommit(true);
            }

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT password_hash FROM students "
                    + "WHERE email = 'sara@example.com'")) {

                boolean passed = false;

                if (rs.next()) {

                    String hash = rs.getString("password_hash");

                    passed =
                        PasswordUtils.verifyPassword("Student123", hash)
                        && !PasswordUtils.verifyPassword("Wrong123", hash);
                }

                System.out.println("Password Verification: "
                        + (passed ? "PASS" : "FAIL"));
            }

            System.out.println("--- Test Completed ---");
        }
    }

    private static void testConstraint(
            Statement stmt,
            String testName,
            String sql,
            String expectedError) throws SQLException {

        try {

            stmt.executeUpdate(sql);
            System.out.println(testName + ": FAIL");

        } catch (SQLException e) {

            if (e.getMessage().contains(expectedError)) {
                System.out.println(testName + ": PASS");
            } else {
                throw e;
            }
        }
    }
}