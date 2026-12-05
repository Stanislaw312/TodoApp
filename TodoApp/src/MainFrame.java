import javax.swing.*;
import java.awt.*;

/** Main window switches between the login and task screens. */
class MainFrame extends JFrame {
    private final LocalStore store;
    private final JPanel screens = new JPanel(new CardLayout());
    private final LoginPanel loginPanel;
    private TasksPanel tasksPanel;

    MainFrame(LocalStore store) {
        super("My Tasks - Offline");
        this.store = store;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 420));
        setSize(780, 530);
        setLocationRelativeTo(null);
        loginPanel = new LoginPanel(this, store);
        screens.add(loginPanel, "login");
        setContentPane(screens);
        getRootPane().setDefaultButton(loginPanel.loginButton());
    }

    void openAccount(Account account) {
        if (tasksPanel != null) screens.remove(tasksPanel);
        tasksPanel = new TasksPanel(this, store, account);
        screens.add(tasksPanel, "tasks");
        getRootPane().setDefaultButton(null);
        ((CardLayout) screens.getLayout()).show(screens, "tasks");
    }

    void logout() {
        ((CardLayout) screens.getLayout()).show(screens, "login");
        if (tasksPanel != null) {
            screens.remove(tasksPanel);
            tasksPanel = null;
        }
        loginPanel.reset();
        getRootPane().setDefaultButton(loginPanel.loginButton());
    }
}
