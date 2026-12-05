import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;

/** Swing table model. */
class TaskTableModel extends AbstractTableModel {
    private final Account account;
    private final String[] columns = {"Title", "Description", "Deadline", "Status"};

    TaskTableModel(Account account) {
        this.account = account;
    }

    @Override public int getRowCount() { return account.tasks.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Class<?> getColumnClass(int column) {
        return column == 2 ? LocalDate.class : column == 3 ? TaskStatus.class : String.class;
    }

    @Override public Object getValueAt(int row, int column) {
        Task task = account.tasks.get(row);
        switch (column) {
            case 0: return task.title;
            case 1: return task.description.replace('\n', ' ').replace('\r', ' ');
            case 2: return task.deadline;
            case 3: return task.status;
            default: throw new IndexOutOfBoundsException();
        }
    }
}
