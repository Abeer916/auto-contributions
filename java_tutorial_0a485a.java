// Learning Objective:
// This tutorial teaches you how to implement a basic file system watcher in Java using `java.nio.file.WatchService`.
// You will learn how to monitor a directory for changes (creation, modification, deletion of files/subdirectories)
// and log these events to the console. This is a fundamental skill for applications needing to react to
// file system activities, such as automatic data processing, syncing, or backup tools.

// We will focus on:
// 1. Creating a WatchService.
// 2. Registering a directory for specific event types.
// 3. Polling for events using WatchKey.
// 4. Processing WatchEvents and extracting relevant information.
// 5. Resetting the WatchKey to continue monitoring.

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.TimeUnit; // Not strictly used for sleep here, but useful context for blocking methods
import java.time.LocalDateTime;

public class FileSystemWatcherTutorial {

    public static void main(String[] args) {
        // --- 1. Define the directory to watch ---
        // For demonstration, we'll watch a temporary directory.
        // You can change this to any path you want to monitor.
        // For example: Paths.get(System.getProperty("user.home"), "myWatchedFolder");
        Path directoryToWatch = Paths.get("./temp_watched_dir");

        // --- Ensure the directory exists ---
        // If the directory doesn't exist, WatchService registration might fail or behave unexpectedly.
        try {
            Files.createDirectories(directoryToWatch); // Creates the directory and any necessary parent directories.
            System.out.println("Monitoring changes in directory: " + directoryToWatch.toAbsolutePath());
            System.out.println("You can create, modify, or delete files/folders inside this directory.");
            System.out.println("Press Ctrl+C to stop the watcher.");
        } catch (IOException e) {
            System.err.println("Error creating directory " + directoryToWatch.toAbsolutePath() + ": " + e.getMessage());
            return; // Cannot proceed if the directory cannot be set up.
        }

        // --- 2. Create a WatchService ---
        // WatchService is an object that can detect events and queue them for retrieval.
        // It's part of the default file system provider.
        // We use a try-with-resources statement here. This ensures that the WatchService
        // is automatically closed when the try block finishes or an error occurs,
        // preventing resource leaks.
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {

            // --- 3. Register the directory with the WatchService ---
            // We tell the WatchService which directory to watch and for what types of events.
            // StandardWatchEventKinds define common event types:
            //   - ENTRY_CREATE: A directory entry (file or subdirectory) is created.
            //   - ENTRY_MODIFY: A directory entry is modified.
            //   - ENTRY_DELETE: A directory entry is deleted.
            // The `register` method returns a `WatchKey`. This key represents the registration
            // of the directory with the WatchService.
            directoryToWatch.register(
                watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE
            );

            // --- 4. Start the monitoring loop ---
            // We enter an infinite loop to continuously poll for events.
            // The watcher will keep running until the program is manually stopped (e.g., Ctrl+C).
            while (true) {
                WatchKey key; // A WatchKey represents a registered object and contains the events for it.

                try {
                    // `watchService.take()` blocks until a WatchKey is available.
                    // This means the thread will pause here, consuming no CPU, until
                    // one or more file system events occur in the registered directory.
                    key = watchService.take();
                } catch (InterruptedException e) {
                    // If the thread waiting for events is interrupted, it means we should stop.
                    System.out.println("File system watcher interrupted. Shutting down gracefully.");
                    Thread.currentThread().interrupt(); // Re-assert the interrupt status.
                    break; // Exit the monitoring loop.
                }

                // --- 5. Process events from the WatchKey ---
                // Each WatchKey can contain multiple events that have occurred since the last `take()` call.
                // `key.pollEvents()` retrieves and removes all pending events for this key.
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind(); // Get the type of event (create, modify, delete, overflow).

                    // --- Handle OVERFLOW event ---
                    // An OVERFLOW event indicates that events might have been lost or discarded.
                    // This can happen if events occur too rapidly for the WatchService to process them all.
                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        System.out.println("WARNING: Event OVERFLOW detected - some events might have been lost!");
                        continue; // Skip to the next event.
                    }

                    // The `context()` of the event is a `Path` representing the name of the
                    // file or directory that was affected, relative to the watched directory.
                    Path affectedPath = (Path) event.context();

                    // --- Resolve the full path ---
                    // To get the absolute path of the affected item, we resolve it against
                    // the original directory that we are watching.
                    Path fullPath = directoryToWatch.resolve(affectedPath);

                    // --- Log the event ---
                    // Print out the details: timestamp, event type, and the full path of the affected item.
                    System.out.printf("[%s] %s: %s%n",
                                      LocalDateTime.now(),       // Current timestamp.
                                      kind.name(),               // Name of the event kind (e.g., "ENTRY_CREATE").
                                      fullPath.toAbsolutePath());// The full, absolute path of the file/directory.
                }

                // --- 6. Reset the WatchKey ---
                // VERY IMPORTANT: After processing events, you MUST reset the WatchKey.
                // If you don't reset it, the key will no longer queue further events for
                // the registered directory, and your watcher will stop working for that path.
                boolean valid = key.reset();
                if (!valid) {
                    // If the key is no longer valid (e.g., the watched directory was deleted or moved),
                    // then we should exit the monitoring loop as we can no longer watch it.
                    System.out.println("Watch key is no longer valid. The watched directory might have been removed or is inaccessible. Exiting watcher.");
                    break; // Exit the monitoring loop.
                }
            }

        } catch (IOException e) {
            // Catches errors during WatchService creation or directory registration.
            System.err.println("Error setting up file system watcher: " + e.getMessage());
        } finally {
            // Optional: Clean up the created directory on exit.
            // This is good practice for temporary resources used in tutorials.
            try {
                // Files.delete(directoryToWatch); // Only deletes if empty
                Files.walk(directoryToWatch)
                     .sorted(java.util.Comparator.reverseOrder()) // Delete files before directories
                     .map(Path::toFile)
                     .forEach(java.io.File::delete);
                System.out.println("Cleaned up temporary directory: " + directoryToWatch.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Error cleaning up temporary directory: " + e.getMessage());
            }
        }
    }
}

/*
Example Usage / How to Test:

1.  Compile the Java code:
    javac FileSystemWatcherTutorial.java

2.  Run the compiled code:
    java FileSystemWatcherTutorial

3.  Observe the output:
    You should see a message indicating which directory is being watched, for example:
    "Monitoring changes in directory: /your/project/path/temp_watched_dir"
    "You can create, modify, or delete files/folders inside this directory."
    "Press Ctrl+C to stop the watcher."

4.  While the program is running, open another terminal or a file explorer and navigate
    to the 'temp_watched_dir' (it should have been created in the same directory where you ran the Java program).

5.  Perform the following actions inside 'temp_watched_dir' and observe the output in the terminal running the Java program:

    a.  Create a new file:
        touch temp_watched_dir/new_file.txt
        (You should see: "[2023-10-27T10:30:00.123] ENTRY_CREATE: /your/project/path/temp_watched_dir/new_file.txt")

    b.  Modify an existing file:
        echo "Hello WatchService" > temp_watched_dir/new_file.txt
        (You should see: "[2023-10-27T10:30:01.456] ENTRY_MODIFY: /your/project/path/temp_watched_dir/new_file.txt")

    c.  Create a new directory:
        mkdir temp_watched_dir/sub_folder
        (You should see: "[2023-10-27T10:30:02.789] ENTRY_CREATE: /your/project/path/temp_watched_dir/sub_folder")

    d.  Delete a file:
        rm temp_watched_dir/new_file.txt
        (You should see: "[2023-10-27T10:30:03.012] ENTRY_DELETE: /your/project/path/temp_watched_dir/new_file.txt")

    e.  Delete a directory:
        rmdir temp_watched_dir/sub_folder
        (You should see: "[2023-10-27T10:30:04.345] ENTRY_DELETE: /your/project/path/temp_watched_dir/sub_folder")

6.  To stop the watcher, press Ctrl+C in the terminal where the Java program is running.
    You will see the "File system watcher interrupted. Shutting down gracefully." message,
    followed by the cleanup message.
*/