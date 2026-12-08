import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * NoteStorage.java
 * All Java File I/O of the project lives here (no database is used).
 * Notes are stored in a plain text file, one note per line.
 */
public class NoteStorage {

    private final Path path;

    public NoteStorage(String fileName) {
        this.path = Paths.get(fileName);
    }

    public boolean exists() {
        return Files.exists(path);
    }

    public Path getPath() {
        return path.toAbsolutePath();
    }

    /** READ: loads every note from the file (empty list if file is missing). */
    public List<Note> load() {
        List<Note> notes = new ArrayList<>();
        if (!Files.exists(path)) return notes;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    notes.add(Note.fromLine(line));
                } catch (IllegalArgumentException ex) {
                    System.err.println("Skipping bad line: " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading notes: " + e.getMessage());
        }
        return notes;
    }

    /** CREATE: appends one new note to the end of the file. */
    public void append(Note note) {
        try (BufferedWriter writer = Files.newBufferedWriter(path,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(note.toLine());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving note: " + e.getMessage());
        }
    }

    /** UPDATE / DELETE: rewrites the whole file with the given list. */
    public void saveAll(List<Note> notes) {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Note n : notes) {
                writer.write(n.toLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error rewriting notes file: " + e.getMessage());
        }
    }

    /** EXPORT: writes the given notes to a readable Markdown file. */
    public void exportMarkdown(List<Note> notes, String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# My Knowledge Base");
        lines.add("");
        for (Note n : notes) {
            lines.add("## " + n.getTitle());
            lines.add("*Category: " + n.getCategory() + " | Tags: " + n.getTags()
                    + " | Date: " + n.getDate() + "*");
            lines.add("");
            lines.add(n.getContent());
            lines.add("");
            lines.add("---");
            lines.add("");
        }
        Files.write(Paths.get(fileName), lines);
    }
}
