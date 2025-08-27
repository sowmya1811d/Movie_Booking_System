import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;

public class Main {
    public static void main(String[] args) {
        try {
            // Set system look and feel (native styling)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Clean up dialog UI
            UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // remove focus border on JOptionPane buttons
            UIManager.put("OptionPane.messageFont", new FontUIResource(new Font("Segoe UI", Font.PLAIN, 14)));
            UIManager.put("OptionPane.buttonFont", new FontUIResource(new Font("Segoe UI", Font.BOLD, 13)));
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new Login();
        });
    }
}
