import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;

/** Registration and login form. */
class LoginPanel extends JPanel {
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JLabel message = new JLabel(" ");
    private final JButton login = new JButton("Log in");
    private final MainFrame frame;
    private final LocalStore store;

    LoginPanel(MainFrame frame, LocalStore store) {
        super(new GridBagLayout());
        this.frame = frame;
        this.store = store;
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        JLabel title = new JLabel("My Tasks", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        form.add(title, c);
        form.add(new JLabel("Local account - no internet required", SwingConstants.CENTER), c);
        form.add(new JLabel("Username:"), c);
        form.add(username, c);
        form.add(new JLabel("Password:"), c);
        form.add(password, c);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton register = new JButton("Create account");
        buttons.add(login);
        buttons.add(register);
        form.add(buttons, c);
        message.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(message, c);
        add(form);
        login.addActionListener(e -> authenticate(false));
        register.addActionListener(e -> authenticate(true));
    }

    JButton loginButton() { return login; }

    void reset() {
        username.setText("");
        password.setText("");
        message.setText(" ");
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void authenticate(boolean register) {
        String name = username.getText().trim();
        char[] secret = password.getPassword();
        try {
            if (register) {
                store.register(name, secret);
                message.setText("Account created. You can now log in.");
                password.setText("");
                password.requestFocusInWindow();
            } else {
                Account account = store.authenticate(name, secret);
                if (account == null) {
                    message.setText("Incorrect username or password.");
                } else {
                    password.setText("");
                    message.setText(" ");
                    frame.openAccount(account);
                }
            }
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        } catch (IOException | GeneralSecurityException ex) {
            JOptionPane.showMessageDialog(this, "Operation failed:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(secret, '\0');
        }
    }
}
