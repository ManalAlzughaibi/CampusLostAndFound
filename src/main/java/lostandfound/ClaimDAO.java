/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lostandfound;

/**
 *
 * @author manna
 */   
import java.sql.Connection; // Database connection
import java.sql.PreparedStatement; // Safe SQL statement
import java.sql.ResultSet; // Query result rows
import java.sql.SQLException; // Database error type
import java.util.ArrayList; // List implementation
import java.util.List; // List interface

public class ClaimDAO { // Database operations and rules for claims

public static class ClaimResult { // Result returned by submitClaim
    private final boolean success; // True if saved, false if blocked
    private final String message; // Message shown to user

    public ClaimResult(boolean success, String message) { // Set result values
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() { // Get success status
        return success;
    }

    public String getMessage() { // Get message text
        return message;
    }
}

public ClaimResult submitClaim(int studentId, int itemId, String claimDetails, String claimDate) throws SQLException { // Submit new claim
    String itemSql = "SELECT status, report_type FROM items WHERE item_id = ?"; // Check item status and type
    String duplicateSql = "SELECT COUNT(*) FROM claims WHERE student_id = ? AND item_id = ? AND status = 'Pending'"; // Check duplicate Pending claim
    String insertSql = "INSERT INTO claims (student_id, item_id, claim_details, claim_date, status) VALUES (?, ?, ?, ?, 'Pending')"; // Insert claim as Pending

    try (Connection conn = DatabaseConnection.getConnection()) { // Open and auto-close connection

        try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) { // Prepare item query
            itemStmt.setInt(1, itemId); // Bind item_id
            try (ResultSet rs = itemStmt.executeQuery()) { // Run item query
                if (!rs.next()) { // Item does not exist
                    return new ClaimResult(false, "Selected item was not found.");
                }

                String itemStatus = rs.getString("status"); // Read item status
                String reportType = rs.getString("report_type"); // Read item report_type

                if ("Returned".equalsIgnoreCase(itemStatus)) { // Block returned items
                    return new ClaimResult(false, "This item has already been returned and cannot be claimed.");
                }

                if (!"Found".equalsIgnoreCase(reportType)) { // Allow claims on Found items only
                    return new ClaimResult(false, "Ownership claims can only be submitted for found items.");
                }
            }
        }

        try (PreparedStatement dupStmt = conn.prepareStatement(duplicateSql)) { // Prepare duplicate check
            dupStmt.setInt(1, studentId); // Bind student_id
            dupStmt.setInt(2, itemId); // Bind item_id
            try (ResultSet rs = dupStmt.executeQuery()) { // Run count query
                if (rs.next() && rs.getInt(1) > 0) { // Pending claim already exists
                    return new ClaimResult(false, "You already have a pending claim for this item.");
                }
            }
        }

        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) { // Prepare insert statement
            insertStmt.setInt(1, studentId); // Bind student_id
            insertStmt.setInt(2, itemId); // Bind item_id
            insertStmt.setString(3, claimDetails); // Bind claim_details
            insertStmt.setString(4, claimDate); // Bind claim_date

            int rowsInserted = insertStmt.executeUpdate(); // Execute insert
            if (rowsInserted > 0) { // Saved successfully
                return new ClaimResult(true, "Claim submitted successfully and is now Pending review.");
            }
            return new ClaimResult(false, "Claim could not be saved."); // Fallback if not saved
        }
    }
}

public List<Claim> getClaimsByStudent(int studentId) throws SQLException { // Get claims for one student
    String sql = "SELECT claim_id, student_id, item_id, claim_details, claim_date, status "
    + "FROM claims WHERE student_id = ? ORDER BY claim_id DESC"; // Newest first
    List<Claim> claims = new ArrayList<>(); // List to store Claim objects

    try (Connection conn = DatabaseConnection.getConnection(); // Open connection
         PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepare query

        stmt.setInt(1, studentId); // Bind student_id
        try (ResultSet rs = stmt.executeQuery()) { // Execute SELECT
            while (rs.next()) { // Loop through rows
                Claim claim = new Claim( // Create Claim using full constructor
                        rs.getInt("claim_id"),
                        rs.getInt("student_id"),
                        rs.getInt("item_id"),
                        rs.getString("claim_details"),
                        rs.getString("claim_date"),
                        rs.getString("status")
                );
                claims.add(claim); // Add Claim to list
            }
        }
    }
    return claims; // Return list of claims
}
}        
