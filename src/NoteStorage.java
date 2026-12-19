import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class NoteStorage {
    private static final String DATA_FILE = "notes.bin";
    private static final String EXPORT_DIR = "export";

    public void saveNotes(List<Note> notes) throws IOException {
        try (FileOutputStream fOut = new FileOutputStream(DATA_FILE);
             ObjectOutputStream out = new ObjectOutputStream(fOut)) {
            out.writeObject(notes);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Note> loadNotes() throws IOException, ClassNotFoundException {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (FileInputStream fIn = new FileInputStream(file);
             ObjectInputStream in = new ObjectInputStream(fIn)) {
            return (List<Note>) in.readObject();
        }
    }

    public String exportNoteToTxt(Note note) throws IOException {
        File directory = new File(EXPORT_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String safeFileName = note.getTitle().replaceAll("[\\\\/:*?\"<>|]", "_") + ".txt";
        File exportFile = new File(directory, safeFileName);

        try (FileWriter writer = new FileWriter(exportFile)) {
            writer.write("Title: " + note.getTitle() + System.lineSeparator());
            writer.write("Date: " + note.getCreatedDate() + System.lineSeparator());
            writer.write("--------------------" + System.lineSeparator());
            writer.write(note.getContent());
        }

        return exportFile.getPath();
    }
}