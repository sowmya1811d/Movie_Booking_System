import java.awt.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class SeatSelection extends JFrame {
    private int slotId;
    private String username;
    private Set<String> selectedSeats = new HashSet<>();
    private final int ROWS = 5;
    private final int COLS = 6;
    private final Map<String, Integer> seatPrices = new HashMap<>();

    public SeatSelection(int slotId, String username) {
        this.slotId = slotId;
        this.username = username;

        setTitle("Seat Selection");
        setSize(550, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // SCREEN label
        JLabel screenLabel = new JLabel("SCREEN", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Arial", Font.BOLD, 18));
        screenLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(screenLabel, BorderLayout.NORTH);

        // Seat panel
        JPanel seatPanel = new JPanel(new GridLayout(ROWS, COLS, 8, 8));
        seatPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Fetch already booked seats from DB
        Set<String> bookedSeats = new HashSet<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT seats FROM bookings WHERE slot_id = ?")) {
            ps.setInt(1, slotId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String[] seats = rs.getString("seats").split(",");
                bookedSeats.addAll(Arrays.asList(seats));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Create seats
        for (int row = 0; row < ROWS; row++) {
            for (int col = 1; col <= COLS; col++) {
                String seat = (char) ('A' + row) + String.valueOf(col);
                int price = getSeatPriceByRow(row);
                seatPrices.put(seat, price);

                JToggleButton seatBtn = new JToggleButton(seat);
                seatBtn.setFont(new Font("Arial", Font.PLAIN, 12));
                seatBtn.setFocusPainted(false);

                if (bookedSeats.contains(seat)) {
                    seatBtn.setEnabled(false);
                    seatBtn.setBackground(Color.RED);
                    seatBtn.setToolTipText("Already booked");
                } else {
                    seatBtn.setBackground(Color.LIGHT_GRAY);
                    seatBtn.setToolTipText("₹" + price);
                    seatBtn.addActionListener(e -> {
                        if (seatBtn.isSelected()) {
                            selectedSeats.add(seat);
                            seatBtn.setBackground(new Color(40, 180, 99)); // Green
                        } else {
                            selectedSeats.remove(seat);
                            seatBtn.setBackground(Color.LIGHT_GRAY);
                        }
                    });
                }

                seatPanel.add(seatBtn);
            }
        }

        add(seatPanel, BorderLayout.CENTER);

        // Confirm Booking button
        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setBackground(new Color(0, 102, 0)); // Dark green
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 16));
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        confirmBtn.setOpaque(true);
        confirmBtn.setContentAreaFilled(true);
        confirmBtn.setBorderPainted(false);
        confirmBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        confirmBtn.addActionListener(e -> confirmBooking());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(confirmBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private int getSeatPriceByRow(int row) {
        if (row == 0 || row == 1) return 100;
        else if (row == 2) return 150;
        else return 200;
    }

    private void confirmBooking() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one seat.");
            return;
        }

        String seatList = String.join(",", selectedSeats);
        double price = selectedSeats.stream().mapToInt(seatPrices::get).sum();

        try (Connection conn = DatabaseConnection.getConnection()) {
            int userId = -1;
            PreparedStatement userStmt = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
            userStmt.setString(1, username);
            ResultSet userRs = userStmt.executeQuery();
            if (userRs.next()) userId = userRs.getInt("id");
            if (userId == -1) throw new Exception("User not found");

            PreparedStatement slotStmt = conn.prepareStatement(
                "SELECT s.date, s.time, m.title, m.image_path FROM slots s JOIN movies m ON s.movie_id = m.id WHERE s.id = ?");
            slotStmt.setInt(1, slotId);
            ResultSet rs = slotStmt.executeQuery();

            String date = "", time = "", title = "", imagePath = "";
            if (rs.next()) {
                date = rs.getString("date");
                time = rs.getString("time");
                title = rs.getString("title");
                imagePath = rs.getString("image_path");
            }

            PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO bookings (user_id, slot_id, seats, total_price) VALUES (?, ?, ?, ?)");
            insert.setInt(1, userId);
            insert.setInt(2, slotId);
            insert.setString(3, seatList);
            insert.setDouble(4, price);
            insert.executeUpdate();

            showTicket(title, seatList, date, time, price, imagePath);
            dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Booking failed.");
        }
    }

    private void showTicket(String title, String seats, String date, String time, double price, String imagePath) {
        JDialog ticketDialog = new JDialog(this, "Your Ticket", true);
        ticketDialog.setSize(500, 450);
        ticketDialog.setLayout(new BorderLayout());
        ticketDialog.setLocationRelativeTo(this);

        JLabel poster = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(new ImageIcon(imagePath).getImage().getScaledInstance(200, 250, Image.SCALE_SMOOTH));
            poster.setIcon(icon);
            poster.setHorizontalAlignment(SwingConstants.CENTER);
        } catch (Exception e) {
            poster.setText("[Image not available]");
        }

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        infoPanel.add(createTicketLabel("🎬 Movie:", title));
        infoPanel.add(createTicketLabel("🪑 Seats:", seats));
        infoPanel.add(createTicketLabel("📅 Date:", date));
        infoPanel.add(createTicketLabel("⏰ Time:", time));
        infoPanel.add(createTicketLabel("💰 Total:", "₹" + price));

        JPanel content = new JPanel(new BorderLayout());
        content.add(poster, BorderLayout.NORTH);
        content.add(infoPanel, BorderLayout.CENTER);

        ticketDialog.add(content, BorderLayout.CENTER);
        ticketDialog.setVisible(true);
    }

    private JPanel createTicketLabel(String title, String value) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel labelTitle = new JLabel(title);
        labelTitle.setFont(new Font("Arial", Font.BOLD, 15));
        JLabel labelValue = new JLabel(value);
        labelValue.setFont(new Font("Arial", Font.PLAIN, 15));
        panel.add(labelTitle);
        panel.add(labelValue);
        panel.setOpaque(false);
        return panel;
    }

    public static void main(String[] args) {
        new SeatSelection(1, "JohnDoe");
    }
}
