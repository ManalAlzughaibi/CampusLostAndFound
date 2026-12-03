package lostandfound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReportItemFrame extends JFrame {

    private final int loggedInStudentId;
    private final ItemDAO itemDAO = new ItemDAO();

    private JTextField itemNameField = new JTextField(22);
    private JTextArea descriptionArea = new JTextArea(3, 22);
    private JTextArea privateDetailsArea = new JTextArea(3, 22);
    private JTextField locationField = new JTextField(22);
    private JTextField dateField = new JTextField(LocalDate.now().toString(), 22);

    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"Lost", "Found"});

    private JComboBox<String> categoryBox = new JComboBox<>();

    public ReportItemFrame(int studentId) {

        loggedInStudentId = studentId;

        setTitle("Report Lost or Found Item");
        setSize(570, 590);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildForm();
        loadCategories();
    }

    private void buildForm() {

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));

        descriptionArea.setLineWrap(true);
        privateDetailsArea.setLineWrap(true);

        form.add(new JLabel("Report type:"));
        form.add(typeBox);

        form.add(new JLabel("Item name:"));
        form.add(itemNameField);

        form.add(new JLabel("Category:"));
        form.add(categoryBox);

        form.add(new JLabel("Location:"));
        form.add(locationField);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Public description:"));
        form.add(new JScrollPane(descriptionArea));

        form.add(new JLabel("Private details:"));
        form.add(new JScrollPane(privateDetailsArea));

        JLabel privacyNote = new JLabel(
            "<html><i>Private details are for verification "
            + "and must not be shown in public search results.</i></html>");

        form.add(privacyNote);
        form.add(new JLabel(""));

        JButton submitButton = new JButton("Submit report");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(clearButton);
        buttons.add(submitButton);

        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                submitReport();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        add(new JLabel("Report an item found or lost on campus."),
            BorderLayout.NORTH);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void loadCategories() {

        try {
            List<String> categories = itemDAO.getCategories();

            for (String category : categories) {
                categoryBox.addItem(category);
            }

            if (categoryBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No item categories were found in the shared database.",
                    "Categories unavailable",
                    JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void submitReport() {

        String name = itemNameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String privateDetails = privateDetailsArea.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();

        String category = (String) categoryBox.getSelectedItem();
        String reportType = (String) typeBox.getSelectedItem();

        if (name.isEmpty() || description.isEmpty()
                || location.isEmpty() || date.isEmpty()
                || category == null) {

            JOptionPane.showMessageDialog(this,
                "Please complete all required fields.",
                "Missing information",
                JOptionPane.WARNING_MESSAGE);

            return;
        }


        try {

            LocalDate.parse(date);

            int categoryId = itemDAO.getCategoryId(category);

            Item item = new Item(0, loggedInStudentId, categoryId,
                category, name, description, privateDetails,
                location, date, reportType, "Open");

            itemDAO.addItem(item);

            JOptionPane.showMessageDialog(this,
                "Your item report was submitted successfully.");

            clearForm();

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(this,
                "Enter the date in YYYY-MM-DD format.",
                "Invalid date",
                JOptionPane.WARNING_MESSAGE);

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void clearForm() {

        itemNameField.setText("");
        descriptionArea.setText("");
        privateDetailsArea.setText("");
        locationField.setText("");
        dateField.setText(LocalDate.now().toString());

        typeBox.setSelectedIndex(0);

        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }
    }

    private void showDatabaseError(Exception ex) {

        JOptionPane.showMessageDialog(this,
            "Could not complete the database operation:\n"
            + ex.getMessage(),
            "Database error",
            JOptionPane.ERROR_MESSAGE);
    }
}
