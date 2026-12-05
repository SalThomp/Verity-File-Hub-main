import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

// reusable pop-up form. every section makes one kinda like this:
//
//   new FormDialog("New task")
//       .text("Name", "", true)
//       .area("Description", "")
//       .date("Due date", "2026-12-04", true)
//       .choice("Status", List.of("Not Started", "In Progress", "Completed"), "Not Started")
//       .show();
//
// show() hands back whatever they typed, keyed by the label (dates come back as "YYYY-MM-DD"),
// or Optional.empty() if they hit Cancel
public class FormDialog {
    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final GridPane grid = new GridPane();
    private final Map<String, Control> fields = new LinkedHashMap<>();
    private final Map<String, Boolean> required = new HashMap<>();
    private final Label errorLabel = new Label();
    private int row = 0;

    public FormDialog(String title) {
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setText("Save");
        dialog.getDialogPane().lookupButton(ButtonType.OK).getStyleClass().add("primary");

        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 4, 4, 4));
        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints inputs = new ColumnConstraints();
        inputs.setHgrow(Priority.ALWAYS);
        inputs.setMinWidth(320);
        grid.getColumnConstraints().addAll(labels, inputs);

        errorLabel.getStyleClass().add("error");
        dialog.getDialogPane().setContent(grid);
        Styles.apply(dialog.getDialogPane());
    }

    // regular one-line text box
    public FormDialog text(String label, String initial, boolean isRequired) {
        TextField field = new TextField(initial == null ? "" : initial);
        add(label, field, isRequired);
        return this;
    }

    // bigger multi-line box (descriptions, note content, etc)
    public FormDialog area(String label, String initial) {
        return area(label, initial, 4);
    }

    public FormDialog area(String label, String initial, int rows) {
        TextArea field = new TextArea(initial == null ? "" : initial);
        field.setWrapText(true);
        field.setPrefRowCount(rows);
        add(label, field, false);
        return this;
    }

    // calendar date picker. initial should be "YYYY-MM-DD" or empty
    public FormDialog date(String label, String initial, boolean isRequired) {
        DatePicker picker = new DatePicker();
        LocalDate start = new TimeDateTracker().parseDate(initial);
        picker.setValue(start);
        picker.setPromptText("Pick a date");
        picker.setMaxWidth(Double.MAX_VALUE);
        add(label, picker, isRequired);
        return this;
    }

    // drop-down
    public FormDialog choice(String label, List<String> options, String initial) {
        List<String> all = new ArrayList<>(options);
        if (initial != null && !initial.isEmpty() && !all.contains(initial)) {
            all.add(initial); // keeps old values that got saved before this list existed
        }
        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll(all);
        box.setValue(initial != null && !initial.isEmpty() ? initial : (all.isEmpty() ? null : all.get(0)));
        box.setMaxWidth(Double.MAX_VALUE);
        add(label, box, false);
        return this;
    }

    private void add(String label, Control control, boolean isRequired) {
        Label l = new Label(isRequired ? label + " *" : label);
        grid.add(l, 0, row);
        grid.add(control, 1, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
        fields.put(label, control);
        required.put(label, isRequired);
        row++;
    }

    public Optional<Map<String, String>> show() {
        grid.add(errorLabel, 1, row);

        // don't let the dialog close if a required field is empty
        Button save = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        save.addEventFilter(ActionEvent.ACTION, event -> {
            Map<String, String> values = values();
            for (String label : fields.keySet()) {
                if (required.get(label) && values.get(label).isBlank()) {
                    errorLabel.setText(label + " is required.");
                    fields.get(label).requestFocus();
                    event.consume();
                    return;
                }
            }
        });

        // puts the cursor in the first box so you can just start typing
        if (!fields.isEmpty()) {
            Control first = fields.values().iterator().next();
            dialog.setOnShown(e -> first.requestFocus());
        }

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            return Optional.of(values());
        }
        return Optional.empty();
    }

    private Map<String, String> values() {
        Map<String, String> values = new LinkedHashMap<>();
        for (Map.Entry<String, Control> entry : fields.entrySet()) {
            Control c = entry.getValue();
            String value = "";
            if (c instanceof TextField tf) {
                value = tf.getText().trim();
            } else if (c instanceof TextArea ta) {
                value = ta.getText().trim();
            } else if (c instanceof DatePicker dp) {
                LocalDate d = readDate(dp);
                value = d == null ? "" : d.toString();
            } else if (c instanceof ComboBox<?> cb) {
                value = cb.getValue() == null ? "" : cb.getValue().toString();
            }
            values.put(entry.getKey(), value);
        }
        return values;
    }

    // if someone types a date instead of clicking the calendar, use what they typed
    private LocalDate readDate(DatePicker picker) {
        String typed = picker.getEditor().getText();
        if (typed == null || typed.isBlank()) {
            return null; // they cleared the box
        }
        try {
            LocalDate parsed = picker.getConverter().fromString(typed);
            if (parsed != null) {
                return parsed;
            }
        } catch (Exception ignored) {
            // couldn't read it as a date, so just use whatever the picker has
        }
        return picker.getValue();
    }
}
