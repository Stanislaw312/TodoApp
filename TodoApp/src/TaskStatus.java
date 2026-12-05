/** Possible states of a task. */
enum TaskStatus {
    TO_DO("To do"),
    IN_PROGRESS("In progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    @Override public String toString() { return label; }
}
