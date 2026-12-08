# Personal Knowledge Management System (PKMS)

A desktop application built with **Java**, **JavaFX** and **Java File Handling** to capture, organise and quickly find notes. Notes are stored permanently in a plain text file (`notes.tsv`), so no database is needed.

> Micro Project · Java Programming · Class CSE-5

## Team

| Name | Roll No. |
|------|----------|
| GORIGE THARUN | 2025DCSBT10355 |
| GUNTHOTI VIJAY ANAND | 2025DCSBT10375 |
| SHAIK INTHIYAZ | 2025DCSBT10406 |
| GOWTHAM SAHU | 2025DCSBT10364 |
| GOTTAM GOVARDHANA REDDY | 2025DCSBT10359 |

## Features

- **Add Note**: title, category (General, Java, Study, Ideas, Projects, Reference), comma-separated tags and content
- **Sortable table** of all notes (Title, Category, Tags, Date)
- **Instant search** across title, tags and content
- **Category filter** that works together with search
- **View and edit** a note in the editor panel
- **Delete with confirmation**
- **Statistics bar**: total notes, notes shown and per-category count
- **Export to Markdown** (`knowledge_export.md`)
- Input validation and three sample notes on the first run

## Tech Stack

- Java 17+ (JDK 21 recommended)
- JavaFX 21 (`BorderPane`, `VBox`, `HBox`, `TableView`, `TextArea`, `ComboBox`, `Alert`)
- `ObservableList`, `FilteredList`, `SortedList`
- `java.io` and `java.nio.file` for File I/O, `LocalDate` for dates

## Screenshots

| Main window | Search and filter |
|-------------|-------------------|
| ![Main window](screenshots/1-main-window.png) | ![Search and filter](screenshots/2-search-filter.png) |

| Editing a note | Delete confirmation |
|----------------|---------------------|
| ![Editing a note](screenshots/3-edit-note.png) | ![Delete confirmation](screenshots/4-delete-confirmation.png) |

| Validation alert |
|------------------|
| ![Validation alert](screenshots/5-validation-alert.png) |

## Project Structure

```
├── src/
│   ├── Note.java          # Data model + file line conversion
│   ├── NoteStorage.java   # All File I/O (load, append, saveAll, export)
│   └── PKMSApp.java       # JavaFX user interface and event handling
├── docs/
│   ├── PKMS_Project_Report.docx
│   └── PKMS_Project_Presentation.pptx
├── screenshots/
├── run.bat                # Run on Windows
├── run.sh                 # Run on Linux / macOS
└── pom.xml                # Optional: Maven / IDE import
```

## How to Run

1. Install JDK 17 or later and check with `java -version` and `javac -version`.
2. Download the JavaFX SDK 21 from https://gluonhq.com/products/javafx and extract it (for example to `C:\javafx-sdk-21`).
3. Open `run.bat` (or `run.sh`) and change `PATH_TO_FX` to the `lib` folder of the JavaFX SDK.
4. Open a terminal in the project folder and run `run.bat` (Windows) or `./run.sh` (Linux / macOS).

Run it from the project folder so that `notes.tsv` is created there.

Manual commands:

```bash
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls -d out src\*.java
java  --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls -cp out PKMSApp
```

## Future Scope

- Note linking (wiki-style references)
- Attachments and web links per note
- Dark theme with a JavaFX CSS stylesheet
- Import from Markdown or CSV
- Password protection for private notes
