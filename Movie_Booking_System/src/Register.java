import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class Register extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JComboBox<String> roleCombo;

    public Register() {
        setTitle("Movie Booking - Register");
        setSize(400, 250);
        setResizable(false); // ✅ Fixed size
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panel.add(passwordField);

        panel.add(new JLabel("Role:"));
        roleCombo = new JComboBox<>(new String[]{"customer", "admin"});
        panel.add(roleCombo);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFocusPainted(false);
        registerBtn.addActionListener(e -> registerUser());
        panel.add(registerBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());
        panel.add(cancelBtn);

        add(panel);
        setVisible(true);
    }

    private void registerUser() {
        String username = usernameField.getText().trim().toLowerCase();
        String password = String.valueOf(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration successful!");
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Username already exists!");
        }
    }
}
