import javax.swing.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;

/** Offline task management application. */
public class TodoApp {
    public static void main(String[] args) {
        // Keep standard Swing dialog labels in English on localized systems.
        Locale.setDefault(Locale.ENGLISH);
        JComponent.setDefaultLocale(Locale.ENGLISH);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel also works.
            }
            Path dataFile = Paths.get(System.getProperty("user.home"), ".offline-todo", "data.bin");
            try {
                new MainFrame(new LocalStore(dataFile)).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not read data:\n" + dataFile + "\n" + e.getMessage()
                                + "\nThe file has not been modified.",
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
