package parking;

import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Entry point for the Parking Fee Calculator.
 *
 * <p>Run with: {@code java -cp out parking.Main}</p>
 */
public final class Main {

    private Main() {
        // No instances needed.
    }

    public static void main(String[] args) {
        configureLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            ParkingFrame frame = new ParkingFrame();
            frame.setVisible(true);
        });
    }

    /**
     * Uses the cross-platform look and feel so the window looks the same on
     * Windows, macOS and Linux, then applies a few readable default fonts.
     */
    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            Font base = new Font("SansSerif", Font.PLAIN, 13);
            UIManager.put("Label.font", base);
            UIManager.put("RadioButton.font", base);
            UIManager.put("Button.font", base.deriveFont(Font.BOLD));
            UIManager.put("TextField.font", base.deriveFont(14f));
            UIManager.put("TextArea.font", new Font("Monospaced", Font.PLAIN, 12));
            UIManager.put("OptionPane.messageFont", base);
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            // The current look and feel stays active; this is a safe fallback.
        }
    }
}
