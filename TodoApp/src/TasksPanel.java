import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/** Task screen for the currently logged-in user. */
class TasksPanel extends JPanel {
    private final LocalStore store;
    private final Account account;
    private final TaskTableModel model;
    private final JTable table;
    private final JTextArea details = new JTextArea(5, 30);
    private final JLabel count = new JLabel();
    private final JButton edit = new JButton("Edit");
    private final JButton delete = new JButton("Delete");

    TasksPanel(MainFrame frame, LocalStore store, Account account) {
        super(new BorderLayout(10, 10));
        this.store = store;
        this.account = account;
        setBorder(new EmptyBorder(14, 14, 14, 14));
        JPanel header = new JPanel(new BorderLayout(10, 0));
        JLabel title = new JLabel("Tasks for: " + account.username);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> frame.logout());
        header.add(title, BorderLayout.CENTER);
        header.add(logout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        model = new TaskTableModel(account);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(330);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(105);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetails();
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int column = table.columnAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && column >= 0
                        && selectedIndex() >= 0) {
                    editTask();
                }
            }
        });
        details.setFont(table.getFont());
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        JPanel preview = new JPanel(new BorderLayout());
        preview.setBorder(BorderFactory.createTitledBorder("Selected task details"));
        preview.add(new JScrollPane(details));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), preview);
        split.setResizeWeight(0.75);
        add(split, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton add = new JButton("Add task");
        add.addActionListener(e -> addTask());
        edit.addActionListener(e -> editTask());
        delete.addActionListener(e -> deleteTask());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        footer.add(buttons, BorderLayout.WEST);
        footer.add(count, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        refresh();
    }

    private int selectedIndex() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    private void updateDetails() {
        int index = selectedIndex();
        edit.setEnabled(index >= 0);
        delete.setEnabled(index >= 0);
        if (index < 0) {
            details.setText("");
        } else {
            Task task = account.tasks.get(index);
            details.setText(task.title + "\n\n" + task.description
                    + "\n\nDeadline: " + (task.deadline == null ? "" : task.deadline)
                    + "\nStatus: " + task.status);
            details.setCaretPosition(0);
        }
    }

    private void refresh() {
        model.fireTableDataChanged();
        long done = account.tasks.stream().filter(t -> t.status == TaskStatus.COMPLETED).count();
        count.setText("Completed: " + done + " / " + account.tasks.size());
        updateDetails();
    }

    private void addTask() {
        Task task = TaskDialog.showDialog(this, null);
        if (task != null) persist(() -> store.addTask(account, task));
    }

    private void editTask() {
        int index = selectedIndex();
        if (index < 0) return;
        Task task = TaskDialog.showDialog(this, account.tasks.get(index));
        if (task != null) persist(() -> store.updateTask(account, index, task));
    }

    private void deleteTask() {
        int index = selectedIndex();
        if (index < 0) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete the selected task?",
                "Delete task", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) persist(() -> store.removeTask(account, index));
    }

    private void persist(SaveAction action) {
        try {
            action.run();
            refresh();
        } catch (IOException ex) {
            showSaveError(ex);
        }
    }

    private void showSaveError(IOException ex) {
        JOptionPane.showMessageDialog(this, "Could not save the change:\n" + ex.getMessage(),
                "Save error", JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    private interface SaveAction { void run() throws IOException; }
}
