import java.awt.*;
import java.sql.*;
import javax.swing.*;
import java.awt.event.*;

public class CustomerDashboard extends JFrame {
    private JPanel moviePanel;
    private String username;

    public CustomerDashboard(String username) {
        this.username = username;

        // Set up the main window
        setTitle("Welcome, " + username);
        setSize(900, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel to display movie cards
        moviePanel = new JPanel();
        moviePanel.setLayout(new GridLayout(0, 3, 20, 20));
        moviePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        moviePanel.setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(moviePanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(new Color(240, 240, 240));
        add(scrollPane, BorderLayout.CENTER);

        loadMovies(); // Load movies from database

        // Logout button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setOpaque(true);
        logoutBtn.setBackground(new Color(220, 53, 69)); // Red
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(true);

        logoutBtn.addActionListener(e -> {
            new Login(); // Go back to login
            dispose();
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(30, 30, 30));
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadMovies() {
        moviePanel.removeAll();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM movies")) {

            while (rs.next()) {
                int movieId = rs.getInt("id");
                String title = rs.getString("title");
                String genre = rs.getString("genre");
                String imagePath = rs.getString("image_path");

                JPanel card = new JPanel(new BorderLayout());
                card.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
                card.setPreferredSize(new Dimension(250, 350));
                card.setBackground(Color.WHITE);

                JLabel titleLabel = new JLabel("<html><center>" + title + "<br><i>(" + genre + ")</i></center></html>", SwingConstants.CENTER);
                titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
                titleLabel.setForeground(new Color(0, 51, 102));
                card.add(titleLabel, BorderLayout.NORTH);

                ImageIcon icon;
                try {
                    icon = new ImageIcon(new ImageIcon(imagePath).getImage().getScaledInstance(200, 250, Image.SCALE_SMOOTH));
                } catch (Exception e) {
                    icon = new ImageIcon(); // Fallback
                }

                JLabel imageLabel = new JLabel(icon);
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                card.add(imageLabel, BorderLayout.CENTER);

                JButton slotBtn = new JButton("View Slots");
                slotBtn.setOpaque(true);
                slotBtn.setBackground(new Color(0, 123, 255)); // Blue
                slotBtn.setForeground(Color.WHITE);
                slotBtn.setFont(new Font("Arial", Font.BOLD, 13));
                slotBtn.setFocusPainted(false);
                slotBtn.setBorderPainted(false);
                slotBtn.setContentAreaFilled(true);
                slotBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                slotBtn.addActionListener(e -> openSlotSelection(movieId, title));
                card.add(slotBtn, BorderLayout.SOUTH);

                moviePanel.add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        moviePanel.revalidate();
        moviePanel.repaint();
    }

    private void openSlotSelection(int movieId, String title) {
        JDialog slotDialog = new JDialog(this, "Available Slots - " + title, true);
        slotDialog.setSize(400, 300);
        slotDialog.setLocationRelativeTo(this);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> slotList = new JList<>(listModel);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM slots WHERE movie_id = ?")) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int slotId = rs.getInt("id");
                String date = rs.getString("date");
                String time = rs.getString("time");
                listModel.addElement(slotId + ": " + date + " @ " + time);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JButton bookBtn = new JButton("Proceed to Seat Selection");
        bookBtn.setOpaque(true);
        bookBtn.setBackground(new Color(40, 167, 69)); // Green
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Arial", Font.BOLD, 14));
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        bookBtn.setContentAreaFilled(true);

        bookBtn.addActionListener(e -> {
            String selected = slotList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(slotDialog, "Please select a slot.");
                return;
            }

            int slotId = Integer.parseInt(selected.split(":")[0].trim());
            slotDialog.dispose();
            new SeatSelection(slotId, username);
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(slotList), BorderLayout.CENTER);
        panel.add(bookBtn, BorderLayout.SOUTH);

        slotDialog.add(panel);
        slotDialog.setVisible(true);
    }

    public static void main(String[] args) {
        new CustomerDashboard("JohnDoe");
    }
}
