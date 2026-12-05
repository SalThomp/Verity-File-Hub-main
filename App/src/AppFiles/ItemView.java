import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// one screen that every section reuses (Tasks, Events, Notes, ...):
// title, search box, a table, and Add / Edit / Delete buttons.
// Sections.java is where each section picks its columns, forms and buttons.
//
// the T just means "whatever kind of row" - TaskItem, NoteItem, etc
public class ItemView<T> extends VBox {
    private final TableView<T> table = new TableView<>();
    private final Supplier<List<T>> loader;
    private final TextField search = new TextField();
    private final List<Function<T, String>> searchable = new ArrayList<>();
    private final HBox actions = new HBox(8);
    private final Button addButton = new Button("+ Add");
    private final Button editButton = new Button("Edit");
    private final Button deleteButton = new Button("Delete");
    private final List<Button> needsSelection = new ArrayList<>();
    private Predicate<T> highlight = item -> false;
    private Predicate<T> faded = item -> false;
    private List<T> allRows = new ArrayList<>();

    public ItemView(String title, String subtitle, String emptyMessage, Supplier<List<T>> loader) {
        this.loader = loader;
        getStyleClass().add("page");

        // top bar: title on the left, search on the right
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("subtitle");
        VBox titles = new VBox(2, titleLabel, subtitleLabel);

        search.setPromptText("Search " + title.toLowerCase() + "...");
        search.getStyleClass().add("search-field");
        search.textProperty().addListener((obs, oldText, newText) -> applyFilter());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, titles, spacer, search);
        header.setAlignment(Pos.CENTER_LEFT);

        // buttons above the table (hidden until a section turns them on)
        addButton.getStyleClass().add("primary");
        deleteButton.getStyleClass().add("danger");
        addButton.setVisible(false);
        addButton.setManaged(false);
        editButton.setVisible(false);
        editButton.setManaged(false);
        deleteButton.setVisible(false);
        deleteButton.setManaged(false);
        actions.getChildren().addAll(addButton, editButton, deleteButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        // the table itself
        table.setPlaceholder(new Label(emptyMessage));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        // overdue rows go red, finished ones go grey
        table.setRowFactory(tv -> new TableRow<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("overdue", "done");
                if (!empty && item != null) {
                    if (highlight.test(item)) {
                        getStyleClass().add("overdue");
                    } else if (faded.test(item)) {
                        getStyleClass().add("done");
                    }
                }
            }
        });

        // buttons that need a row stay greyed out until you click one
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> updateButtons());

        getChildren().addAll(header, actions, table);
    }

    // ---------- setup methods (they all return this so you can chain them) ----------

    // adds a column. getter = how to pull the text out of a row
    public ItemView<T> column(String name, Function<T, String> getter, double prefWidth) {
        TableColumn<T, String> col = new TableColumn<>(name);
        col.setCellValueFactory(cell -> new SimpleStringProperty(nullToEmpty(getter.apply(cell.getValue()))));
        col.setPrefWidth(prefWidth);
        table.getColumns().add(col);
        searchable.add(getter);
        return this;
    }

    // what "+ Add" does. the table refreshes after
    public ItemView<T> onAdd(Runnable action) {
        addButton.setVisible(true);
        addButton.setManaged(true);
        addButton.setOnAction(e -> {
            action.run();
            refresh();
        });
        return this;
    }

    // what "Edit" does (double-clicking a row does the same thing)
    public ItemView<T> onEdit(Consumer<T> action) {
        editButton.setVisible(true);
        editButton.setManaged(true);
        needsSelection.add(editButton);
        editButton.setOnAction(e -> runOnSelected(action));
        table.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                runOnSelected(action);
            }
        });
        updateButtons();
        return this;
    }

    // what "Delete" does. asks "are you sure?" first so nobody deletes stuff by accident
    public ItemView<T> onDelete(Consumer<T> action, Function<T, String> describe) {
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
        needsSelection.add(deleteButton);
        deleteButton.setOnAction(e -> {
            T item = table.getSelectionModel().getSelectedItem();
            if (item != null && Styles.confirm("Delete?", "Delete \"" + describe.apply(item) + "\"? This can't be undone.")) {
                action.accept(item);
                refresh();
            }
        });
        updateButtons();
        return this;
    }

    // extra button for the selected row, like "Mark complete" or "Open"
    public ItemView<T> button(String text, Consumer<T> action) {
        Button b = new Button(text);
        needsSelection.add(b);
        b.setOnAction(e -> runOnSelected(action));
        actions.getChildren().add(actions.getChildren().indexOf(deleteButton), b);
        updateButtons();
        return this;
    }

    // rows that match this show up red (overdue stuff)
    public ItemView<T> highlightWhen(Predicate<T> test) {
        this.highlight = test;
        return this;
    }

    // rows that match this show up grey (finished stuff)
    public ItemView<T> fadeWhen(Predicate<T> test) {
        this.faded = test;
        return this;
    }

    // ---------- data ----------

    // grabs fresh rows from the database
    public ItemView<T> refresh() {
        allRows = loader.get();
        applyFilter();
        return this;
    }

    private void applyFilter() {
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        List<T> shown = new ArrayList<>();
        for (T row : allRows) {
            if (q.isEmpty() || matches(row, q)) {
                shown.add(row);
            }
        }
        table.getItems().setAll(shown);
        updateButtons();
    }

    private boolean matches(T row, String q) {
        for (Function<T, String> getter : searchable) {
            if (nullToEmpty(getter.apply(row)).toLowerCase().contains(q)) {
                return true;
            }
        }
        return false;
    }

    private void runOnSelected(Consumer<T> action) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item != null) {
            action.accept(item);
            refresh();
        }
    }

    private void updateButtons() {
        boolean nothingSelected = table.getSelectionModel().getSelectedItem() == null;
        for (Button b : needsSelection) {
            b.setDisable(nothingSelected);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
