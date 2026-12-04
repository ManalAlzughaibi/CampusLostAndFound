package lostandfound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;

    public LoginFrame() {

        setTitle("Campus Lost and Found");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
                "Campus Lost and Found", JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel subtitle = new JLabel(
                "Login to your account", JLabel.CENTER);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10));

        headerPanel.add(title);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 50, 10, 50));

        emailField = new JTextField();
        passwordField = new JPasswordField();

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        add(formPanel, BorderLayout.CENTER);

        loginButton = new JButton("Login");
        registerButton = new JButton("Create Account");

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 20, 10));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loginButton) {

            login();

        } else if (e.getSource() == registerButton) {

            new RegisterFrame().setVisible(true);
            dispose();
        }
    }

    private void login() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter your email and password.");
            return;
        }

        String sql = "SELECT student_id, name, password_hash, role "
                + "FROM students WHERE email = ?";

        int studentId;
        String name;
        String role;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next() || !PasswordUtils.verifyPassword(
                        password, rs.getString("password_hash"))) {

                    JOptionPane.showMessageDialog(this,
                            "Invalid email or password.");

                    passwordField.setText("");
                    return;
                }

                studentId = rs.getInt("student_id");
                name = rs.getString("name");
                role = rs.getString("role");
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to access the database.");
            return;

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to verify account.");
            return;
        }

        passwordField.setText("");

        openDashboard(studentId, name, role);
    }

    private void openDashboard(int studentId, String name, String role) {

        if ("Student".equals(role)) {

            JOptionPane.showMessageDialog(this,
                    "Welcome " + name + "\nStudent login successful.");
            new StudentDashboard(studentId).setVisible(true);
            dispose();

        } else if ("Admin".equals(role)) {

            JOptionPane.showMessageDialog(this,
                    "Welcome " + name + "\nAdmin login successful.");
            new AdminDashboard().setVisible(true);
            dispose();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Invalid user role.");
        }
    }
}