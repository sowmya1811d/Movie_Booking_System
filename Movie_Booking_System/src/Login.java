import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class Login extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    public Login() {
        setTitle("Movie Booking - Login");
        setSize(400, 250);
        setResizable(false); // ✅ Fixed size
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1)); // ✅ Clean border
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1)); // ✅ Clean border
        panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFocusPainted(false); // ✅ Remove focus border
        loginBtn.addActionListener(e -> loginUser());
        panel.add(loginBtn);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFocusPainted(false); // ✅ Remove focus border
        registerBtn.addActionListener(e -> new Register());
        panel.add(registerBtn);

        add(panel);
        setVisible(true);
    }

    private void loginUser() {
        String username = usernameField.getText().trim().toLowerCase();
        String password = String.valueOf(passwordField.getPassword());

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE lower(username) = ? AND password = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();
                if (rs.getString("role").equalsIgnoreCase("admin")) {
                    new AdminDashboard();
                } else {
                    new CustomerDashboard(username);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
