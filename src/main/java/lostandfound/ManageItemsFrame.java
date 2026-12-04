package lostandfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ManageItemsFrame extends JFrame {

    private final ItemDAO itemDAO = new ItemDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student ID", "Type", "Item", "Category",
                     "Location", "Report date", "Status", "Description"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(model);

    private JTextField nameField = new JTextField(13);
    private JTextArea descriptionArea = new JTextArea(3, 18);
    private JTextArea privateDetailsArea = new JTextArea(3, 18);
    private JTextField locationField = new JTextField(12);
    private JTextField dateField = new JTextField(10);

    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"Lost", "Found"});

    private JComboBox<String> categoryBox = new JComboBox<>();

    public ManageItemsFrame() {

        setTitle("Admin - Manage Item Reports");
        setSize(1120, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildUI();
        loadCategories();
        refreshTable();
    }

    private void buildUI() {

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(
            new ListSelectionListener() {

                public void valueChanged(ListSelectionEvent e) {

                    if (!e.getValueIsAdjusting()
                            && table.getSelectedRow() >= 0) {

                        fillEditorFromSelectedRow();
                    }
                }
            }
        );

        JPanel editor = new JPanel(new GridLayout(7, 2, 8, 8));

        descriptionArea.setLineWrap(true);
        privateDetailsArea.setLineWrap(true);

        editor.add(new JLabel("Item name:"));
        editor.add(nameField);

        editor.add(new JLabel("Category:"));
        editor.add(categoryBox);

        editor.add(new JLabel("Report type:"));
        editor.add(typeBox);

        editor.add(new JLabel("Location:"));
        editor.add(locationField);

        editor.add(new JLabel("Report date:"));
        editor.add(dateField);

        editor.add(new JLabel("Public description:"));
        editor.add(new JScrollPane(descriptionArea));

        editor.add(new JLabel("Private details:"));
        editor.add(new JScrollPane(privateDetailsArea));

        JButton refreshButton = new JButton("Refresh");
        JButton updateButton = new JButton("Update selected");
        JButton deleteButton = new JButton("Delete selected");
        JButton clearButton = new JButton("Clear selection");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(refreshButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateSelected();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteSelected();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                table.clearSelection();
                clearEditor();
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());

        south.add(editor, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(south, BorderLayout.SOUTH);
    }

    private void loadCategories() {

        try {

            List<String> categories = itemDAO.getCategories();

            for (String category : categories) {
                categoryBox.addItem(category);
            }

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void refreshTable() {

        model.setRowCount(0);

        try {

            List<Item> items = itemDAO.getAllItems();

            for (Item item : items) {

                model.addRow(new Object[]{
                    item.getItemId(),
                    item.getStudentId(),
                    item.getReportType(),
                    item.getItemName(),
                    item.getCategoryName(),
                    item.getLocation(),
                    item.getReportDate(),
                    item.getStatus(),
                    item.getDescription()
                });
            }

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void fillEditorFromSelectedRow() {

        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            return;
        }

        int row = table.getSelectedRow();

        int itemId = Integer.parseInt(
            String.valueOf(model.getValueAt(row, 0)));

        try {

            Item selected = null;

            List<Item> items = itemDAO.getAllItems();

            for (Item item : items) {

                if (item.getItemId() == itemId) {
                    selected = item;
                    break;
                }
            }

            if (selected == null) {
                return;
            }

            nameField.setText(selected.getItemName());
            categoryBox.setSelectedItem(selected.getCategoryName());
            typeBox.setSelectedItem(selected.getReportType());
            locationField.setText(selected.getLocation());
            dateField.setText(selected.getReportDate());
            descriptionArea.setText(selected.getDescription());

            privateDetailsArea.setText(
                selected.getPrivateDetails() == null
                ? "" : selected.getPrivateDetails());

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void updateSelected() {

        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Select an item report first.");
            return;
        }

        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String privateDetails = privateDetailsArea.getText().trim();
        String location = locationField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String date = dateField.getText().trim();

        if (name.isEmpty() || description.isEmpty()
                || location.isEmpty() || category == null
                || date.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                "Complete all required fields.");

            return;
        }


        try {

            LocalDate.parse(date);

            int row = table.getSelectedRow();

            int itemId = Integer.parseInt(
                String.valueOf(model.getValueAt(row, 0)));

            int studentId = Integer.parseInt(
                String.valueOf(model.getValueAt(row, 1)));

            int categoryId = itemDAO.getCategoryId(category);

            Item item = new Item(itemId, studentId, categoryId,
                category, name, description, privateDetails,
                location, date, (String) typeBox.getSelectedItem(),
                String.valueOf(model.getValueAt(row, 7)));

            itemDAO.updateItem(item);

            JOptionPane.showMessageDialog(this,
                "Item report updated successfully.");

            refreshTable();
            clearEditor();

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(this,
                "Use YYYY-MM-DD for the report date.");

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteSelected() {

        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Select an item report first.");
            return;
        }

        int row = table.getSelectedRow();

        int itemId = Integer.parseInt(
            String.valueOf(model.getValueAt(row, 0)));

        int answer = JOptionPane.showConfirmDialog(this,
            "Delete this item report?\n"
            + "The existing database schema uses ON DELETE CASCADE,\n"
            + "so claims linked to this item will also be deleted.",
            "Confirm deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            itemDAO.deleteItem(itemId);

            JOptionPane.showMessageDialog(this,
                "Item report deleted.");

            refreshTable();
            clearEditor();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void clearEditor() {

        nameField.setText("");
        descriptionArea.setText("");
        privateDetailsArea.setText("");
        locationField.setText("");
        dateField.setText("");

        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }

        typeBox.setSelectedIndex(0);
    }

    private void showDatabaseError(Exception ex) {

        JOptionPane.showMessageDialog(this,
            "Unable to complete the database operation. Please try again.",
            "Database error",
            JOptionPane.ERROR_MESSAGE);
    }
}
