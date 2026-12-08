import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * PKMSApp.java
 * Personal Knowledge Management System - JavaFX user interface + event handling.
 * Data is stored with Java File I/O (see NoteStorage.java). No database.
 */
public class PKMSApp extends Application {

    private static final String FILE_NAME   = "notes.tsv";
    private static final String EXPORT_FILE = "knowledge_export.md";
    private static final String[] CATEGORIES =
            {"General", "Java", "Study", "Ideas", "Projects", "Reference"};

    private final NoteStorage storage = new NoteStorage(FILE_NAME);
    private final ObservableList<Note> masterData = FXCollections.observableArrayList();
    private FilteredList<Note> filteredData;

    private TableView<Note> table;
    private TextField searchField;
    private ComboBox<String> filterBox;
    private TextField titleField;
    private TextField tagsField;
    private ComboBox<String> categoryBox;
    private TextArea contentArea;
    private final Label statusLabel = new Label();

    @Override
    public void start(Stage stage) {
        loadNotes();

        // ---------- Top bar : search + category filter + export ----------
        searchField = new TextField();
        searchField.setPromptText("Search title, tags or content...");
        searchField.setPrefWidth(260);

        filterBox = new ComboBox<>();
        filterBox.getItems().add("All");
        filterBox.getItems().addAll(CATEGORIES);
        filterBox.setValue("All");

        Button exportBtn = new Button("Export to Markdown");
        exportBtn.setOnAction(e -> exportNotes());

        HBox topBar = new HBox(10, new Label("Search:"), searchField,
                new Label("Category:"), filterBox, exportBtn);
        topBar.setPadding(new Insets(10));

        // ---------- Centre : notes table ----------
        filteredData = new FilteredList<>(masterData, n -> true);
        SortedList<Note> sortedData = new SortedList<>(filteredData);

        table = new TableView<>();
        table.setItems(sortedData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());

        TableColumn<Note, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);

        TableColumn<Note, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setPrefWidth(90);

        TableColumn<Note, String> tagCol = new TableColumn<>("Tags");
        tagCol.setCellValueFactory(new PropertyValueFactory<>("tags"));
        tagCol.setPrefWidth(130);

        TableColumn<Note, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(90);

        table.getColumns().add(titleCol);
        table.getColumns().add(catCol);
        table.getColumns().add(tagCol);
        table.getColumns().add(dateCol);

        // When a row is selected, show it in the editor form.
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldN, newN) -> {
            if (newN != null) {
                titleField.setText(newN.getTitle());
                categoryBox.setValue(newN.getCategory());
                tagsField.setText(newN.getTags());
                contentArea.setText(newN.getContent());
            }
        });

        // ---------- Right : editor form ----------
        titleField = new TextField();
        titleField.setPromptText("Title");

        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(CATEGORIES);
        categoryBox.setValue("General");

        tagsField = new TextField();
        tagsField.setPromptText("Tags (comma separated)");

        contentArea = new TextArea();
        contentArea.setPromptText("Write your note here...");
        contentArea.setWrapText(true);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        Button addBtn = new Button("Add New");
        Button updateBtn = new Button("Update Selected");
        Button deleteBtn = new Button("Delete Selected");
        Button clearBtn = new Button("Clear Form");
        HBox buttonRow = new HBox(8, addBtn, updateBtn, deleteBtn, clearBtn);

        VBox form = new VBox(8,
                new Label("Note Editor"),
                new Label("Title"), titleField,
                new Label("Category"), categoryBox,
                new Label("Tags"), tagsField,
                new Label("Content"), contentArea,
                buttonRow);
        form.setPadding(new Insets(10));
        form.setPrefWidth(340);

        // ---------- Bottom : status bar ----------
        HBox bottomBar = new HBox(statusLabel);
        bottomBar.setPadding(new Insets(8, 10, 8, 10));

        // ---------- Event handlers ----------
        addBtn.setOnAction(e -> addNote());
        updateBtn.setOnAction(e -> updateNote());
        deleteBtn.setOnAction(e -> deleteNote());
        clearBtn.setOnAction(e -> clearForm());
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());
        filterBox.setOnAction(e -> applyFilter());

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(table);
        root.setRight(form);
        root.setBottom(bottomBar);

        updateStatus();

        stage.setTitle("Personal Knowledge Management System");
        stage.setScene(new Scene(root, 960, 520));
        stage.show();
    }

    // ===================== Operations =====================

    private void addNote() {
        if (!isFormValid()) return;
        Note note = new Note(
                String.valueOf(System.currentTimeMillis()),
                LocalDate.now().toString(),
                categoryBox.getValue(),
                titleField.getText().trim(),
                tagsField.getText().trim(),
                contentArea.getText().trim());
        masterData.add(note);
        storage.append(note);
        clearForm();
        updateStatus();
    }

    private void updateNote() {
        Note selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a note in the table first.");
            return;
        }
        if (!isFormValid()) return;
        Note updated = new Note(
                selected.getId(),
                selected.getDate(),
                categoryBox.getValue(),
                titleField.getText().trim(),
                tagsField.getText().trim(),
                contentArea.getText().trim());
        int index = masterData.indexOf(selected);
        masterData.set(index, updated);
        storage.saveAll(masterData);
        updateStatus();
    }

    private void deleteNote() {
        Note selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a note in the table first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getTitle() + "\"?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            masterData.remove(selected);
            storage.saveAll(masterData);
            clearForm();
            updateStatus();
        }
    }

    private void exportNotes() {
        try {
            storage.exportMarkdown(filteredData, EXPORT_FILE);
            showAlert(Alert.AlertType.INFORMATION,
                    filteredData.size() + " note(s) exported to " + EXPORT_FILE);
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Export failed: " + ex.getMessage());
        }
    }

    private void applyFilter() {
        String text = searchField.getText();
        String category = filterBox.getValue();
        filteredData.setPredicate(n ->
                n.matches(text) && (category.equals("All") || n.getCategory().equals(category)));
        updateStatus();
    }

    // ===================== Helpers =====================

    private void loadNotes() {
        boolean firstRun = !storage.exists();
        masterData.addAll(storage.load());
        if (firstRun && masterData.isEmpty()) {
            addSample("Java Collections", "Java", "java, collections",
                    "List keeps order, Set avoids duplicates, Map stores key-value pairs.");
            addSample("JavaFX Layouts", "Study", "javafx, ui",
                    "VBox = vertical, HBox = horizontal, BorderPane = top/left/center/right/bottom.");
            addSample("Mini Project Idea", "Ideas", "project, idea",
                    "Build a desktop app that stores data using File I/O only.");
        }
    }

    private void addSample(String title, String cat, String tags, String body) {
        Note n = new Note(String.valueOf(System.nanoTime()), LocalDate.now().toString(),
                cat, title, tags, body);
        masterData.add(n);
        storage.append(n);
    }

    private boolean isFormValid() {
        if (titleField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Title cannot be empty.");
            return false;
        }
        if (contentArea.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Content cannot be empty.");
            return false;
        }
        return true;
    }

    private void clearForm() {
        titleField.clear();
        tagsField.clear();
        contentArea.clear();
        categoryBox.setValue("General");
        table.getSelectionModel().clearSelection();
    }

    private void updateStatus() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Note n : masterData) {
            counts.merge(n.getCategory(), 1, Integer::sum);
        }
        statusLabel.setText("Total notes: " + masterData.size()
                + "  |  Showing: " + filteredData.size()
                + "  |  By category: " + counts);
    }

    private void showAlert(Alert.AlertType type, String message) {
        new Alert(type, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
