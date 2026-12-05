import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// home screen: greeting, quick counts, and what's coming up soon
public class TodayView extends ScrollPane {
    private final DataReader reader = new DataReader();
    private final TimeDateTracker time = new TimeDateTracker();

    // goTo jumps to another section by name, like goTo.accept("Tasks")
    public TodayView(Consumer<String> goTo) {
        int userId = Session.currentUserId;
        List<TaskItem> tasks = reader.getTasks(userId);
        List<GoalItem> goals = reader.getGoals(userId);
        List<EventItem> events = reader.getEvents(userId);
        List<ReminderItem> reminders = reader.getReminders(userId);

        // ----- top part -----
        Label greeting = new Label(greeting() + ", " + Session.currentUserName);
        greeting.getStyleClass().add("page-title");
        Label date = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        date.getStyleClass().add("subtitle");
        VBox header = new VBox(2, greeting, date);

        // ----- the number cards -----
        long openTasks = tasks.stream().filter(t -> !isDone(t.status())).count();
        long overdue = tasks.stream().filter(t -> !isDone(t.status()) && time.isOverdue(t.dueDate())).count()
                + goals.stream().filter(g -> !isDone(g.status()) && time.isOverdue(g.dueDate())).count();
        long eventsThisWeek = events.stream().filter(e -> time.isWithinDays(e.date(), 7)).count();
        long activeGoals = goals.stream().filter(g -> !isDone(g.status())).count();

        HBox stats = new HBox(14,
                statCard("Open tasks", openTasks, false, () -> goTo.accept("Tasks")),
                statCard("Overdue", overdue, overdue > 0, () -> goTo.accept("Tasks")),
                statCard("Events this week", eventsThisWeek, false, () -> goTo.accept("Events")),
                statCard("Active goals", activeGoals, false, () -> goTo.accept("Goals")));

        // ----- the lists -----
        List<String[]> dueSoon = new ArrayList<>();
        for (TaskItem t : tasks) {
            if (!isDone(t.status()) && (time.isOverdue(t.dueDate()) || time.isWithinDays(t.dueDate(), 7))) {
                dueSoon.add(new String[] {"Task", t.name(), time.describeDue(t.dueDate())});
            }
        }
        for (GoalItem g : goals) {
            if (!isDone(g.status()) && (time.isOverdue(g.dueDate()) || time.isWithinDays(g.dueDate(), 7))) {
                dueSoon.add(new String[] {"Goal", g.name(), time.describeDue(g.dueDate())});
            }
        }

        List<String[]> upcoming = new ArrayList<>();
        for (EventItem e : events) {
            if (time.isWithinDays(e.date(), 7)) {
                upcoming.add(new String[] {"Event", e.name(), time.describeEvent(e.date())});
            }
        }

        List<String[]> dueReminders = new ArrayList<>();
        for (ReminderItem r : reminders) {
            if (!isDone(r.status()) && (time.isDueNow(r.date()) || time.isWithinDays(r.date(), 7))) {
                dueReminders.add(new String[] {"Reminder", r.desc(), time.describeDue(r.date())});
            }
        }

        GridPane lists = new GridPane();
        lists.setHgap(14);
        lists.setVgap(14);
        VBox dueCard = listCard("Due in the next 7 days", dueSoon, "Nothing due this week.");
        VBox eventCard = listCard("Upcoming events", upcoming, "No events in the next 7 days.");
        VBox reminderCard = listCard("Reminders", dueReminders, "No reminders right now.");
        lists.add(dueCard, 0, 0);
        lists.add(eventCard, 1, 0);
        lists.add(reminderCard, 0, 1, 2, 1);
        for (VBox card : List.of(dueCard, eventCard, reminderCard)) {
            GridPane.setHgrow(card, Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
        }

        VBox page = new VBox(18, header, stats, lists);
        page.getStyleClass().add("page");

        setContent(page);
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent; -fx-background: #f6f5f2;");
    }

    private VBox statCard(String label, long count, boolean warn, Runnable onClick) {
        Label number = new Label(String.valueOf(count));
        number.getStyleClass().add("card-count");
        if (warn) {
            number.getStyleClass().add("warn");
        }
        Label text = new Label(label);
        text.getStyleClass().add("muted");
        VBox card = new VBox(2, number, text);
        card.getStyleClass().add("card");
        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(e -> onClick.run());
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    // each row is {kind, name, when}
    private VBox listCard(String title, List<String[]> rows, String emptyText) {
        Label heading = new Label(title);
        heading.getStyleClass().add("card-title");
        VBox card = new VBox(8, heading);
        card.getStyleClass().add("card");

        if (rows.isEmpty()) {
            Label empty = new Label(emptyText);
            empty.getStyleClass().add("muted");
            card.getChildren().add(empty);
        }
        for (String[] row : rows) {
            Label kind = new Label(row[0]);
            kind.getStyleClass().add("muted");
            kind.setMinWidth(70);
            Label name = new Label(row[1]);
            name.setWrapText(true);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label when = new Label(row[2]);
            when.getStyleClass().add("tag");
            if (row[2].startsWith("Overdue") || row[2].equals("Due today")) {
                when.getStyleClass().add("warn");
            }
            HBox line = new HBox(10, kind, name, spacer, when);
            line.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(line);
        }
        return card;
    }

    private static String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }

    private static boolean isDone(String status) {
        return "Completed".equalsIgnoreCase(status) || "Done".equalsIgnoreCase(status);
    }
}
