import javax.swing.*;

/**
 * VirtualStockSimulator.java — Entry Point
 * Launches the LoginPage, which hands off to MainDashboard on success.
 */
public class VirtualStockSimulator {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginPage().setVisible(true);
        });
    }
}
