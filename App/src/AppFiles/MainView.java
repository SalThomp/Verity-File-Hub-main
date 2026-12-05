import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// what you see after logging in: sidebar on the left, whatever section you picked on the right
public class MainView extends BorderPane {
    private final Map<String, Supplier<Node>> sections = new LinkedHashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    public MainView(Runnable onLogout) {
        // sidebar buttons, in order. want a new section? just add a line here
        sections.put("Today", () -> new TodayView(this::show));
        sections.put("Tasks", Sections::tasks);
        sections.put("Events", Sections::events);
        sections.put("Goals", Sections::goals);
        sections.put("Notes", Sections::notes);
        sections.put("Reminders", Sections::reminders);
        sections.put("Categories", Sections::categories);
        sections.put("Files", Sections::files);

        // ----- sidebar -----
        Label appName = new Label("Verity");
        appName.getStyleClass().add("app-name");
        VBox sidebar = new VBox(appName);
        sidebar.getStyleClass().add("sidebar");

        for (String name : sections.keySet()) {
            Button b = new Button(name);
            b.getStyleClass().add("nav-button");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> show(name));
            navButtons.put(name, b);
            sidebar.getChildren().add(b);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label user = new Label("Signed in as " + Session.currentUserName);
        user.getStyleClass().add("user-label");
        user.setWrapText(true);
        Button logout = new Button("Log out");
        logout.getStyleClass().add("logout-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());
        sidebar.getChildren().addAll(spacer, user, logout);

        setLeft(sidebar);
        show("Today");

        // once the window's up, pop up any reminders that are due
        Platform.runLater(this::showDueReminders);
    }

    // swaps the right side to a section (and reloads its data)
    public void show(String name) {
        Supplier<Node> maker = sections.get(name);
        if (maker == null) {
            return;
        }
        setCenter(maker.get());
        navButtons.forEach((n, b) -> {
            b.getStyleClass().remove("active");
            if (n.equals(name)) {
                b.getStyleClass().add("active");
            }
        });
    }

    private void showDueReminders() {
        TimeDateTracker time = new TimeDateTracker();
        List<String> due = new ArrayList<>();
        for (ReminderItem r : new DataReader().getReminders(Session.currentUserId)) {
            boolean pending = !"Done".equalsIgnoreCase(r.status());
            if (pending && time.isDueNow(r.date())) {
                due.add("• " + r.desc() + "  (" + time.describeDue(r.date()) + ")");
            }
        }
        if (!due.isEmpty()) {
            String title = due.size() == 1 ? "You have 1 reminder" : "You have " + due.size() + " reminders";
            Styles.message(Alert.AlertType.INFORMATION, title,
                    String.join("\n", due) + "\n\nMark them done in Reminders to stop seeing this.");
        }
    }
}
