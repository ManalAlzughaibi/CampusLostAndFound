package lostandfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public List<String> getCategories() throws SQLException {
        List<String> categories = new ArrayList<>();

        String sql = "SELECT category_name FROM item_categories "
                   + "ORDER BY category_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        }

        return categories;
    }

    public int getCategoryId(String categoryName) throws SQLException {
        String sql = "SELECT category_id FROM item_categories "
                   + "WHERE category_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoryName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("category_id");
                }
            }
        }

        throw new SQLException("The selected category was not found.");
    }

    public void addItem(Item item) throws SQLException {
        String sql = "INSERT INTO items "
                   + "(student_id, category_id, item_name, description, "
                   + "private_details, location, report_date, report_type, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Open')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, item.getStudentId());
            stmt.setInt(2, item.getCategoryId());
            stmt.setString(3, item.getItemName());
            stmt.setString(4, item.getDescription());
            stmt.setString(5, item.getPrivateDetails());
            stmt.setString(6, item.getLocation());
            stmt.setString(7, item.getReportDate());
            stmt.setString(8, item.getReportType());

            stmt.executeUpdate();
        }
    }

    public List<Item> getAllItems() throws SQLException {
        String sql = "SELECT i.item_id, i.student_id, i.category_id, "
                   + "c.category_name, i.item_name, i.description, "
                   + "i.private_details, i.location, i.report_date, "
                   + "i.report_type, i.status "
                   + "FROM items i "
                   + "JOIN item_categories c ON i.category_id = c.category_id "
                   + "ORDER BY i.item_id DESC";

        List<Item> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(mapRow(rs));
            }
        }

        return items;
    }

    public List<Item> getItemsByStudent(int studentId) throws SQLException {
        String sql = "SELECT i.item_id, i.student_id, i.category_id, "
                   + "c.category_name, i.item_name, i.description, "
                   + "i.private_details, i.location, i.report_date, "
                   + "i.report_type, i.status "
                   + "FROM items i "
                   + "JOIN item_categories c ON i.category_id = c.category_id "
                   + "WHERE i.student_id = ? "
                   + "ORDER BY i.item_id DESC";

        List<Item> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }

        return items;
    }

    public void updateItem(Item item) throws SQLException {
        String sql = "UPDATE items "
                   + "SET category_id = ?, item_name = ?, description = ?, "
                   + "private_details = ?, location = ?, report_date = ?, "
                   + "report_type = ? "
                   + "WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, item.getCategoryId());
            stmt.setString(2, item.getItemName());
            stmt.setString(3, item.getDescription());
            stmt.setString(4, item.getPrivateDetails());
            stmt.setString(5, item.getLocation());
            stmt.setString(6, item.getReportDate());
            stmt.setString(7, item.getReportType());
            stmt.setInt(8, item.getItemId());

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("The item report no longer exists.");
            }
        }
    }

    public void deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM items WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, itemId);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("The item report was not found.");
            }
        }
    }

    private Item mapRow(ResultSet rs) throws SQLException {
        return new Item(
            rs.getInt("item_id"),
            rs.getInt("student_id"),
            rs.getInt("category_id"),
            rs.getString("category_name"),
            rs.getString("item_name"),
            rs.getString("description"),
            rs.getString("private_details"),
            rs.getString("location"),
            rs.getString("report_date"),
            rs.getString("report_type"),
            rs.getString("status")
        );
    }
}
