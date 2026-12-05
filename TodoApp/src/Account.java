import java.util.ArrayList;
import java.util.List;

/** Account data, including the private task list and password hash. */
class Account {
    final String username;
    final byte[] salt;
    final byte[] passwordHash;
    final List<Task> tasks = new ArrayList<>();

    Account(String username, byte[] salt, byte[] passwordHash) {
        this.username = username;
        this.salt = salt.clone();
        this.passwordHash = passwordHash.clone();
    }
}
