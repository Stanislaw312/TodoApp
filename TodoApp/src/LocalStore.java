import java.io.*;
import java.nio.file.*;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Local data store. Loads accounts into memory and saves after each change. */
class LocalStore {
    private static final int MAGIC = 0x544F444F; // TODO
    private static final int VERSION = 2;
    private static final int MAX_ACCOUNTS = 100_000;
    private static final int MAX_TASKS = 1_000_000;
    private final Path file;
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    LocalStore(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        load();
    }

    private static String key(String name) { return name.trim().toLowerCase(Locale.ROOT); }

    void register(String name, char[] password) throws IOException, GeneralSecurityException {
        name = name.trim();
        if (name.isEmpty() || name.length() > 40)
            throw new IllegalArgumentException("Enter a username between 1 and 40 characters.");
        if (password.length < 8)
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        String key = key(name);
        if (accounts.containsKey(key)) throw new IllegalArgumentException("This username already exists.");
        if (accounts.size() >= MAX_ACCOUNTS) throw new IllegalArgumentException("Account limit reached.");
        byte[] salt = Passwords.newSalt();
        Account account = new Account(name, salt, Passwords.hash(password, salt));
        accounts.put(key, account);
        try {
            save();
        } catch (IOException e) {
            accounts.remove(key);
            throw e;
        }
    }

    Account authenticate(String name, char[] password) throws GeneralSecurityException {
        Account account = accounts.get(key(name));
        return account != null && Passwords.verify(password, account.salt, account.passwordHash) ? account : null;
    }

    void addTask(Account account, Task task) throws IOException {
        if (account.tasks.size() >= MAX_TASKS) throw new IOException("Task limit reached.");
        account.tasks.add(task);
        try { save(); }
        catch (IOException e) { account.tasks.remove(account.tasks.size() - 1); throw e; }
    }

    void updateTask(Account account, int index, Task task) throws IOException {
        Task previous = account.tasks.set(index, task);
        try { save(); }
        catch (IOException e) { account.tasks.set(index, previous); throw e; }
    }

    void removeTask(Account account, int index) throws IOException {
        Task previous = account.tasks.remove(index);
        try { save(); }
        catch (IOException e) { account.tasks.add(index, previous); throw e; }
    }

    private void load() throws IOException {
        if (Files.notExists(file)) return;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            if (in.readInt() != MAGIC) throw new IOException("Unknown data format.");
            int version = in.readInt();
            if (version != 1 && version != VERSION) throw new IOException("Unknown data format.");
            int numberOfAccounts = readCount(in, MAX_ACCOUNTS);
            for (int i = 0; i < numberOfAccounts; i++) {
                String name = in.readUTF();
                byte[] salt = new byte[Passwords.SALT_LENGTH];
                byte[] hash = new byte[Passwords.HASH_LENGTH];
                in.readFully(salt);
                in.readFully(hash);
                Account account = new Account(name, salt, hash);
                int numberOfTasks = readCount(in, MAX_TASKS);
                for (int j = 0; j < numberOfTasks; j++) {
                    String title = in.readUTF();
                    String description = in.readUTF();
                    if (version == 1) {
                        TaskStatus status = in.readBoolean() ? TaskStatus.COMPLETED : TaskStatus.TO_DO;
                        account.tasks.add(new Task(title.isBlank() ? "Untitled task" : title,
                                description, null, status));
                    } else {
                        String deadline = in.readUTF();
                        try {
                            LocalDate date = deadline.isEmpty() ? null : LocalDate.parse(deadline);
                            TaskStatus status = TaskStatus.valueOf(in.readUTF());
                            account.tasks.add(new Task(title, description, date, status));
                        } catch (IllegalArgumentException | DateTimeParseException e) {
                            throw new IOException("Invalid task data.", e);
                        }
                    }
                }
                if (accounts.putIfAbsent(key(name), account) != null) throw new IOException("Duplicate account in the file.");
            }
            if (in.read() != -1) throw new IOException("Unexpected extra data in the file.");
        }
    }

    private static int readCount(DataInputStream in, int max) throws IOException {
        int value = in.readInt();
        if (value < 0 || value > max) throw new IOException("Invalid record count.");
        return value;
    }

    private void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "todo-", ".tmp");
        try {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(MAGIC);
                out.writeInt(VERSION);
                out.writeInt(accounts.size());
                for (Account account : accounts.values()) {
                    out.writeUTF(account.username);
                    out.write(account.salt);
                    out.write(account.passwordHash);
                    out.writeInt(account.tasks.size());
                    for (Task task : account.tasks) {
                        out.writeUTF(task.title);
                        out.writeUTF(task.description);
                        out.writeUTF(task.deadline == null ? "" : task.deadline.toString());
                        out.writeUTF(task.status.name());
                    }
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
