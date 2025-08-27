import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {
    JTable movieTable;
    DefaultTableModel model;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Movie Booking");
        setSize(800, 400);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"ID", "Title", "Genre", "Description"}, 0);
        movieTable = new JTable(model);
        refreshMovieTable();

        JScrollPane scrollPane = new JScrollPane(movieTable);

        JButton addBtn = new JButton("Add Movie");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton manageSlotsBtn = new JButton("Manage Slots");

        addBtn.setFocusPainted(false);
        deleteBtn.setFocusPainted(false);
        manageSlotsBtn.setFocusPainted(false);

        addBtn.addActionListener(e -> openAddMovieDialog());
        deleteBtn.addActionListener(e -> deleteSelectedMovie());
        manageSlotsBtn.addActionListener(e -> openSlotManager());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(manageSlotsBtn);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void refreshMovieTable() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM movies")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("description")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void openAddMovieDialog() {
        JTextField titleField = new JTextField();
        JTextField genreField = new JTextField();
        JTextField descField = new JTextField();
        JTextField imagePathField = new JTextField();
        imagePathField.setEditable(false);

        JButton browseBtn = new JButton("Browse");
        browseBtn.setFocusPainted(false);
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Movie Poster");
            int result = chooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                imagePathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Genre:"));
        panel.add(genreField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Poster Image:"));
        panel.add(imagePathField);
        panel.add(browseBtn);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Movie", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO movies (title, genre, description, image_path) VALUES (?, ?, ?, ?)")) {
                stmt.setString(1, titleField.getText().trim());
                stmt.setString(2, genreField.getText().trim());
                stmt.setString(3, descField.getText().trim());
                stmt.setString(4, imagePathField.getText().trim());
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Movie added!");
                refreshMovieTable();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding movie\n" + e.getMessage());
            }
        }
    }

    private void deleteSelectedMovie() {
        int selectedRow = movieTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "No movie selected!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure?", "Delete Movie", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM movies WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Movie deleted!");
                refreshMovieTable();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting movie");
            }
        }
    }

    private void openSlotManager() {
        int selectedRow = movieTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a movie first.");
            return;
        }

        int movieId = (int) model.getValueAt(selectedRow, 0);
        String movieTitle = (String) model.getValueAt(selectedRow, 1);

        JDialog slotDialog = new JDialog(this, "Manage Slots - " + movieTitle, true);
        slotDialog.setSize(400, 300);
        slotDialog.setLocationRelativeTo(this);

        DefaultTableModel slotModel = new DefaultTableModel(new String[]{"ID", "Date", "Time"}, 0);
        JTable slotTable = new JTable(slotModel);
        JScrollPane scrollPane = new JScrollPane(slotTable);

        JTextField dateField = new JTextField("2024-04-15");
        JTextField timeField = new JTextField("18:30");

        JButton addSlotBtn = new JButton("Add Slot");
        addSlotBtn.setFocusPainted(false);
        addSlotBtn.addActionListener(e -> {
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO slots (movie_id, date, time) VALUES (?, ?, ?)")) {
                stmt.setInt(1, movieId);
                stmt.setString(2, date);
                stmt.setString(3, time);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(slotDialog, "Slot added!");
                loadSlots(movieId, slotModel);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        inputPanel.add(dateField);
        inputPanel.add(new JLabel("Time (HH:MM):"));
        inputPanel.add(timeField);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        bottomPanel.add(addSlotBtn, BorderLayout.SOUTH);

        slotDialog.add(scrollPane, BorderLayout.CENTER);
        slotDialog.add(bottomPanel, BorderLayout.SOUTH);
        loadSlots(movieId, slotModel);

        slotDialog.setVisible(true);
    }

    private void loadSlots(int movieId, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM slots WHERE movie_id = ?")) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("date"),
                        rs.getString("time")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
