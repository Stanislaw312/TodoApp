TODO APP - Java Swing

Requirements: Java 11 or later. A JDK is required to compile the source code.
No external libraries or internet connection are required.

Run the application (from the TodoApp directory):
    java -jar TodoApp.jar

Compile from source in PowerShell:
    javac -encoding UTF-8 -d out (Get-ChildItem src/*.java).FullName
    java -cp out TodoApp

Compile on Linux/macOS:
    javac -encoding UTF-8 -d out src/*.java
    java -cp out TodoApp

In an IDE: open the TodoApp directory, mark src as the source directory
(if not detected automatically), and run TodoApp.main.

Data: ~/.offline-todo/data.bin (in the user's home directory).
Existing accounts and tasks from version 1 can be read automatically.
Previously completed tasks become Completed; other tasks become To do.
Old blank titles become Untitled task. Old tasks have no deadline.
After the first save, data uses version 2 and cannot be read by older versions.
Back up data.bin before upgrading.

Tasks require a title. Description and deadline may be left blank.
Enter deadlines as YYYY-MM-DD. New tasks default to To do.
Use Edit or double-click a task to change its status or other fields.
Cancelled tasks remain in the list until explicitly deleted.
Accounts and tasks are saved locally after each change.
Passwords use PBKDF2 with individual salts; tasks are not encrypted.
Run only one instance of the application at a time.
