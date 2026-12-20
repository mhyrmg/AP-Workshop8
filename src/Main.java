import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final NotebookManager notebook = new NotebookManager(new NoteStorage());

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleAddNote();
                    break;
                case "2":
                    handleRemoveNote();
                    break;
                case "3":
                    handleShowNotes();
                    break;
                case "4":
                    handleExportNote();
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 5.");
            }
        }

        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n===== Personal Notebook =====");
        System.out.println("1- Add");
        System.out.println("2- Remove");
        System.out.println("3- Notes");
        System.out.println("4- Export");
        System.out.println("5- Exit");
        System.out.print("Choose an option: ");
    }

    private static void handleAddNote() {
        String title;

        while (true) {
            System.out.print("Please choose a title for the note (or enter '0' to return to main menu): ");
            title = scanner.nextLine().trim();

            if (title.equals("0")) {
                return;
            }

            try {
                notebook.validateTitleUnique(title);
                break;
            } catch (IllegalArgumentException | DuplicateNoteTitleException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Ok, feel free to write!");
        System.out.println("Enter '#' on a new line to finish, or '!cancel' to abort and return to main menu:");

        StringBuilder content = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.equals("#")) {
                break;
            }
            if (line.equalsIgnoreCase("!cancel")) {
                System.out.println("Note creation canceled.");
                return;
            }
            if (content.length() > 0) {
                content.append(System.lineSeparator());
            }
            content.append(line);
        }

        try {
            notebook.addNote(title, content.toString());
            System.out.println("The new note has been added successfully!");
        } catch (DuplicateNoteTitleException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (FileNotFoundException e) {
            System.err.println("Could not find or create the storage file: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error occurred while saving the note: " + e.getMessage());
        }
    }

    private static void handleRemoveNote() {
        if (notebook.isEmpty()) {
            System.out.println("No notes available to remove.");
            return;
        }

        while (true) {
            printNotesList("Choose one of the notes to remove or enter '0' to back to main menu:");
            int selection = readSelection();

            if (selection == 0) {
                return;
            }
            if (selection == -1) {
                continue;
            }

            try {
                notebook.removeNote(selection - 1);
                System.out.println("The note has been removed successfully!");
                return;
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (FileNotFoundException e) {
                System.err.println("Storage file not found: " + e.getMessage());
                return;
            } catch (IOException e) {
                System.err.println("I/O error occurred while updating notes: " + e.getMessage());
                return;
            }
        }
    }

    private static void handleShowNotes() {
        if (notebook.isEmpty()) {
            System.out.println("No notes available to show.");
            return;
        }

        while (true) {
            printNotesList("Choose a note to show or enter '0' to back to main menu:");
            int selection = readSelection();

            if (selection == 0) {
                return;
            }
            if (selection == -1) {
                continue;
            }

            try {
                Note note = notebook.getNote(selection - 1);
                System.out.println("\n" + note);
                return;
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void handleExportNote() {
        if (notebook.isEmpty()) {
            System.out.println("No notes available to export.");
            return;
        }

        while (true) {
            printNotesList("Choose a note to export or enter '0' to back to main menu:");
            int selection = readSelection();

            if (selection == 0) {
                return;
            }
            if (selection == -1) {
                continue;
            }

            try {
                String path = notebook.exportNote(selection - 1);
                System.out.println("The note has been exported successfully!");
                System.out.println("You can find it at: " + path);
                return;
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (FileNotFoundException e) {
                System.err.println("Could not create export file: " + e.getMessage());
                return;
            } catch (IOException e) {
                System.err.println("I/O error occurred while exporting the note: " + e.getMessage());
                return;
            }
        }
    }

    private static void printNotesList(String prompt) {
        System.out.println("\n" + prompt);
        List<Note> notes = notebook.getAllNotes();
        for (int i = 0; i < notes.size(); i++) {
            System.out.println((i + 1) + "- " + notes.get(i).getSummary());
        }
        System.out.print("> ");
    }

    private static int readSelection() {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a valid number.");
            return -1;
        }
    }
}