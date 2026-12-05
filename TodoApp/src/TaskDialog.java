import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Task creation and editing form. */
class TaskDialog {
    static Task showDialog(Component parent, Task original) {
        JTextField title = new JTextField(original == null ? "" : original.title, 32);
        JTextArea description = new JTextArea(original == null ? "" : original.description, 8, 32);
        description.setFont(title.getFont());
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JTextField deadline = new JTextField(original == null || original.deadline == null
                ? "" : original.deadline.toString(), 32);
        deadline.setToolTipText("YYYY-MM-DD, for example 2027-01-15");
        JComboBox<TaskStatus> status = new JComboBox<>(TaskStatus.values());
        status.setSelectedItem(original == null ? TaskStatus.TO_DO : original.status);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 0);
        panel.add(new JLabel("Title:"), c);
        panel.add(title, c);
        panel.add(new JLabel("Description:"), c);
        panel.add(new JScrollPane(description), c);
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"), c);
        panel.add(deadline, c);
        panel.add(new JLabel("Status:"), c);
        panel.add(status, c);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    original == null ? "New task" : "Edit task",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return null;
            if (title.getText().isBlank()) {
                JOptionPane.showMessageDialog(parent, "Enter a title.", "Invalid title", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            String dateText = deadline.getText().strip();
            LocalDate date;
            try {
                if (!dateText.isEmpty() && !dateText.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
                    throw new DateTimeParseException("Invalid format", dateText, 0);
                date = dateText.isEmpty() ? null : LocalDate.parse(dateText);
                if (date != null && date.getYear() < 1)
                    throw new DateTimeParseException("Invalid year", dateText, 0);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(parent, "Enter a valid date in YYYY-MM-DD format.",
                        "Invalid deadline", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                return new Task(title.getText(), description.getText(), date, (TaskStatus) status.getSelectedItem());
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage(), "Invalid task", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
