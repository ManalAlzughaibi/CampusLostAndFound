package lostandfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JTable claimsTable;
    private DefaultTableModel tableModel;

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Claims Management Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        tableModel = new DefaultTableModel(
                new String[]{"Claim ID", "Student", "Item", "Details", "Date", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        claimsTable = new JTable(tableModel);
        claimsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(claimsTable);

        JButton approveButton = new JButton("Approve Claim");
        JButton rejectButton = new JButton("Reject Claim");
        JButton manageItemsButton = new JButton("Manage Items");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(manageItemsButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        approveButton.addActionListener(e -> approveClaim());
        rejectButton.addActionListener(e -> rejectClaim());
        manageItemsButton.addActionListener(e -> new ManageItemsFrame().setVisible(true));
        refreshButton.addActionListener(e -> loadClaims());

        loadClaims();
    }

    // Display claims from the database
    private void loadClaims() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT claims.claim_id,
                       students.name,
                       items.item_name,
                       claims.claim_details,
                       claims.claim_date,
                       claims.status
                FROM claims
                JOIN students ON claims.student_id = students.student_id
                JOIN items ON claims.item_id = items.item_id
                ORDER BY claims.claim_id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                        rs.getInt("claim_id"),
                        rs.getString("name"),
                        rs.getString("item_name"),
                        rs.getString("claim_details"),
                        rs.getString("claim_date"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load claims. Please try again later.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Approve a claim and mark the item as returned
    private void approveClaim() {

        int selectedRow = claimsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a claim first.");
            return;
        }

        int claimId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = tableModel.getValueAt(selectedRow, 5).toString();

        if (!status.equals("Pending")) {
            JOptionPane.showMessageDialog(this,
                    "Only pending claims can be approved.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to approve this claim?",
                "Confirm Approval",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateClaim = """
                UPDATE claims
                SET status = 'Approved'
                WHERE claim_id = ? AND status = 'Pending'
                """;

        String updateItem = """
                UPDATE items
                SET status = 'Returned'
                WHERE item_id = (
                    SELECT item_id FROM claims WHERE claim_id = ?
                )
                AND status = 'Open'
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement claimStmt =
                         conn.prepareStatement(updateClaim);
                 PreparedStatement itemStmt =
                         conn.prepareStatement(updateItem)) {

                claimStmt.setInt(1, claimId);

                int updated = claimStmt.executeUpdate();

                if (updated == 0) {
                    conn.rollback();

                    JOptionPane.showMessageDialog(this,
                            "This claim is no longer pending.");

                    loadClaims();
                    return;
                }

                itemStmt.setInt(1, claimId);
                itemStmt.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this,
                        "Claim approved successfully!");

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to approve the claim. Please try again later.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        loadClaims();
    }

    // Reject a claim
    private void rejectClaim() {

        int selectedRow = claimsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a claim first.");
            return;
        }

        int claimId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = tableModel.getValueAt(selectedRow, 5).toString();

        if (!status.equals("Pending")) {
            JOptionPane.showMessageDialog(this,
                    "Only pending claims can be rejected.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to reject this claim?",
                "Confirm Rejection",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = """
                UPDATE claims
                SET status = 'Rejected'
                WHERE claim_id = ? AND status = 'Pending'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, claimId);

            int updated = pstmt.executeUpdate();

            if (updated > 0) {

                JOptionPane.showMessageDialog(this,
                        "Claim rejected successfully!");

            } else {

                JOptionPane.showMessageDialog(this,
                        "This claim is no longer pending.");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to reject the claim. Please try again later.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        loadClaims();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AdminDashboard().setVisible(true);
        });
    }
}