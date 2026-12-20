import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotebookManager {
    private final List<Note> notes;
    private final NoteStorage storage;

    public NotebookManager(NoteStorage storage) {
        this.storage = storage;
        this.notes = loadInitialNotes();
    }

    private List<Note> loadInitialNotes() {
        try {
            return storage.loadNotes();
        } catch (IOException e) {
            System.err.println("Error reading saved notes file: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Saved notes format is incompatible: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public void validateTitleUnique(String title) throws DuplicateNoteTitleException {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        String normalized = title.trim();
        for (Note note : notes) {
            if (note.getTitle().equalsIgnoreCase(normalized)) {
                throw new DuplicateNoteTitleException("A note with the title '" + normalized + "' already exists!");
            }
        }
    }

    public void addNote(String title, String content) throws DuplicateNoteTitleException, IOException {
        validateTitleUnique(title);
        Note newNote = new Note(title, content);
        notes.add(newNote);
        storage.saveNotes(notes);
    }

    public void removeNote(int index) throws IOException {
        validateIndex(index);
        notes.remove(index);
        storage.saveNotes(notes);
    }

    public Note getNote(int index) {
        validateIndex(index);
        return notes.get(index);
    }

    public String exportNote(int index) throws IOException {
        validateIndex(index);
        return storage.exportNoteToTxt(notes.get(index));
    }

    public List<Note> getAllNotes() {
        return Collections.unmodifiableList(notes);
    }

    public boolean isEmpty() {
        return notes.isEmpty();
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= notes.size()) {
            throw new IndexOutOfBoundsException("Invalid note number. Please choose between 1 and " + notes.size() + ".");
        }
    }
}