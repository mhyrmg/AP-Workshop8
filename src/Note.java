import java.io.Serializable;
import java.time.LocalDate;

public class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String content;
    private final LocalDate createdDate;

    public Note(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Note title cannot be empty.");
        }
        this.title = title.trim();
        this.content = content;
        this.createdDate = LocalDate.now();
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public String getSummary() {
        return title + " | " + createdDate;
    }

    @Override
    public String toString() {
        return title + "\nDate: " + createdDate + "\n--------------------\n" + content;
    }
}