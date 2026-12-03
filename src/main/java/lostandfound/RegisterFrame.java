package lostandfound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RegisterFrame extends JFrame implements ActionListener {

    private JTextField nameField, emailField;
    private JPasswordField passwordField, confirmField;
    private JButton registerButton, backButton;

    public RegisterFrame() {

        setTitle("Create Account");
        setSize(450, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Create Student Account", JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10));

        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(8, 1, 5, 5));

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 50, 10, 50));

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Confirm Password:"));
        formPanel.add(confirmField);

        add(formPanel, BorderLayout.CENTER);

        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");

        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 20, 10));

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(registerButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == registerButton) {

            register();

        } else if (e.getSource() == backButton) {

            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please complete all fields.");
            return;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            JOptionPane.showMessageDialog(this,
                    "Invalid email address.");
            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(this,
                    "Password must contain at least 8 characters.");
            return;
        }

        if (!password.equals(confirm)) {

            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.");
            return;
        }

        String sql = "INSERT INTO students "
                + "(name, email, password_hash, role) "
                + "VALUES (?, ?, ?, 'Student') "
                + "ON CONFLICT(email) DO NOTHING";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtils.hashPassword(password));

            int inserted = ps.executeUpdate();

            if (inserted == 0) {

                JOptionPane.showMessageDialog(this,
                        "Email already registered.");
                return;
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to create account.");
            return;

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to process account details.");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Account created successfully!");

        new LoginFrame().setVisible(true);
        dispose();
    }
}