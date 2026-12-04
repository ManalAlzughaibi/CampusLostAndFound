package lostandfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class SearchItemsFrame extends JFrame {

private final int studentId;
private final SearchDAO dao = new SearchDAO();

private JTextField nameField;
private JTextField locationField;
private JTextField dateField;

private JComboBox<String> categoryBox;
private JComboBox<String> statusBox;
private JComboBox<String> typeBox;

private JTable table;
private DefaultTableModel model;

public SearchItemsFrame(int studentId) {

    this.studentId = studentId;

    setTitle("Search and Filter Items");
    setSize(1000, 550);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(null);

    
    nameField = new JTextField();
    locationField = new JTextField();
    dateField = new JTextField();

    categoryBox = new JComboBox<>(new String[]{
        "All", "Electronics", "Books", "Keys",
        "Cards", "Bags", "Accessories", "Other"
    });

    statusBox = new JComboBox<>(new String[]{
        "All", "Open", "Returned"
    });

    typeBox = new JComboBox<>(new String[]{
        "All", "Lost", "Found"
    });

    JPanel filterPanel = new JPanel(new GridLayout(3, 4, 10, 10));

    filterPanel.add(new JLabel("Item Name:"));
    filterPanel.add(nameField);

    filterPanel.add(new JLabel("Category:"));
    filterPanel.add(categoryBox);

    filterPanel.add(new JLabel("Location:"));
    filterPanel.add(locationField);

    filterPanel.add(new JLabel("Date (YYYY-MM-DD):"));
    filterPanel.add(dateField);

    filterPanel.add(new JLabel("Status:"));
    filterPanel.add(statusBox);

    filterPanel.add(new JLabel("Report Type:"));
    filterPanel.add(typeBox);

    
    String[] columns = {
        "ID", "Item Name", "Category", "Location",
        "Date", "Report Type", "Status", "Description"
    };

    model = new DefaultTableModel(columns, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setAutoCreateRowSorter(true);

 
    table.removeColumn(table.getColumnModel().getColumn(7));

    JScrollPane scrollPane = new JScrollPane(table);

 
    JButton searchButton = new JButton("Search");
    JButton resetButton = new JButton("Reset");
    JButton refreshButton = new JButton("Refresh");
    JButton detailsButton = new JButton("View Details");
    JButton claimButton = new JButton("Claim Item");
    JButton backButton = new JButton("Back");

    JPanel buttonPanel = new JPanel(new FlowLayout());

    buttonPanel.add(searchButton);
    buttonPanel.add(resetButton);
    buttonPanel.add(refreshButton);
    buttonPanel.add(detailsButton);
    buttonPanel.add(claimButton);
    buttonPanel.add(backButton);

    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

    mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15));

    mainPanel.add(filterPanel, BorderLayout.NORTH);
    mainPanel.add(scrollPane, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);

    
    searchButton.addActionListener(e -> loadItems());

    refreshButton.addActionListener(e -> loadItems());

    resetButton.addActionListener(e -> {

        nameField.setText("");
        locationField.setText("");
        dateField.setText("");

        categoryBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        typeBox.setSelectedIndex(0);

        loadItems();
    });

    detailsButton.addActionListener(e -> showDetails());
    
    claimButton.addActionListener(e -> claimItem());

    backButton.addActionListener(e -> dispose());

    loadItems();
}


private void loadItems() {

    try {

        java.util.List<Object[]> items = dao.searchItems(
                nameField.getText(),
                categoryBox.getSelectedItem().toString(),
                locationField.getText(),
                dateField.getText(),statusBox.getSelectedItem().toString(),
                typeBox.getSelectedItem().toString()
        );

        model.setRowCount(0);

        for (Object[] item : items) {
            model.addRow(item);
        }

    } catch (SQLException ex) {

        JOptionPane.showMessageDialog(this,
                "Unable to load items.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
    }
}


private void showDetails() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {

        JOptionPane.showMessageDialog(this,
                "Please select an item first.",
                "Warning",
                JOptionPane.WARNING_MESSAGE);

        return;
    }

    int row = table.convertRowIndexToModel(selectedRow);

    Object[] item = new Object[8];

    for (int i = 0; i < item.length; i++) {
        item[i] = model.getValueAt(row, i);
    }

    new ItemDetailsFrame(studentId, item).setVisible(true);
}

private void claimItem() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int itemId = Integer.parseInt(model.getValueAt(row, 0).toString());
        String itemName = model.getValueAt(row, 1).toString();
        String reportType = model.getValueAt(row, 5).toString();
        String status = model.getValueAt(row, 6).toString();

        if (!"Found".equalsIgnoreCase(reportType)) {
            JOptionPane.showMessageDialog(this,
                    "Ownership claims can only be submitted for found items.",
                    "Invalid Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("Returned".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                    "This item has already been returned.",
                    "Item Returned",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SubmitClaimFrame(studentId, itemId, itemName).setVisible(true);
    }
}