import java.time.LocalDate;
import java.util.Objects;

/** Data for a single task. */
class Task {
    final String title;
    final String description;
    final LocalDate deadline;
    final TaskStatus status;

    Task(String title, String description, LocalDate deadline, TaskStatus status) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Enter a title.");
        if (title.length() > 200 || description.length() > 10000)
            throw new IllegalArgumentException("The title can contain up to 200 characters and the description up to 10,000 characters.");
        this.title = title.strip();
        this.description = description;
        this.deadline = deadline;
        this.status = Objects.requireNonNull(status);
    }
}
