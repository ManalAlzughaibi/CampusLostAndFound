package lostandfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchDAO {


public List<Object[]> searchItems(
        String name, String category,
        String location, String date,
        String status, String reportType)
        throws SQLException {

    List<Object[]> items = new ArrayList<>();

    String sql = "SELECT i.item_id, i.item_name, "
            + "c.category_name, i.location, "
            + "i.report_date, i.report_type, "
            + "i.status, i.description "
            + "FROM items i "
            + "JOIN item_categories c "
            + "ON i.category_id = c.category_id "
            + "WHERE i.item_name LIKE ? "
            + "AND c.category_name LIKE ? "
            + "AND i.location LIKE ? "
            + "AND i.report_date LIKE ? "
            + "AND i.status LIKE ? "
            + "AND i.report_type LIKE ? "
            + "ORDER BY i.report_date DESC";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, "%" + name.trim() + "%");
        ps.setString(2, filter(category));
        ps.setString(3, filter(location));
        ps.setString(4, filter(date));
        ps.setString(5, filter(status));
        ps.setString(6, filter(reportType));

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                items.add(new Object[]{
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getString("category_name"),
                    rs.getString("location"),
                    rs.getString("report_date"),
                    rs.getString("report_type"),
                    rs.getString("status"),
                    rs.getString("description")
                });
            }
        }
    }

    return items;
}


public List<Object[]> getAllItems() throws SQLException {
    return searchItems("", "", "", "", "", "");
}


private String filter(String value) {

    if (value == null || value.trim().isEmpty()
            || value.equalsIgnoreCase("All")) {
        return "%";
    }

    return value.trim();
}
}
