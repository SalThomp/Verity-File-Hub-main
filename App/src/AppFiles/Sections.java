import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

// this is where each sidebar section gets built and hooked up to our CRUD classes.
// every create call passes Session.currentUserId so nobody has to type an id.
// want to change a section's columns or form? find its method below
public class Sections {

    public static final List<String> STATUSES = List.of("Not Started", "In Progress", "Completed");
    public static final List<String> REMINDER_STATUSES = List.of("Pending", "Done");

    private static final DataReader reader = new DataReader();
    private static final TimeDateTracker time = new TimeDateTracker();

    // ---------------- Tasks ----------------

    public static ItemView<TaskItem> tasks() {
        TasksCRUD crud = new TasksCRUD();
        ItemView<TaskItem> view = new ItemView<>("Tasks", "Things to get done, sorted by due date.",
                "No tasks yet. Click \"+ Add\" to create one.",
                () -> reader.getTasks(Session.currentUserId));

        view.column("Task", TaskItem::name, 170)
            .column("Description", TaskItem::desc, 240)
            .column("Due date", TaskItem::dueDate, 100)
            .column("Status", TaskItem::status, 100)
            .column("When", t -> isDone(t.status()) ? "" : time.describeDue(t.dueDate()), 130)
            .highlightWhen(t -> !isDone(t.status()) && time.isOverdue(t.dueDate()))
            .fadeWhen(t -> isDone(t.status()))
            .onAdd(() -> taskForm("New task", null).ifPresent(f ->
                    crud.createTask(f.get("Name"), f.get("Description"), f.get("Due date"), f.get("Status"), Session.currentUserId)))
            .onEdit(t -> taskForm("Edit task", t).ifPresent(f ->
                    crud.updateTask(t.id(), f.get("Name"), f.get("Description"), f.get("Due date"), f.get("Status"))))
            .button("Mark complete", t ->
                    crud.updateTask(t.id(), t.name(), t.desc(), t.dueDate(), "Completed"))
            .onDelete(t -> crud.deleteTask(t.id()), TaskItem::name);
        return view.refresh();
    }

    private static Optional<Map<String, String>> taskForm(String title, TaskItem t) {
        return new FormDialog(title)
                .text("Name", t == null ? "" : t.name(), true)
                .area("Description", t == null ? "" : t.desc())
                .date("Due date", t == null ? time.getToday() : t.dueDate(), true)
                .choice("Status", STATUSES, t == null ? "Not Started" : t.status())
                .show();
    }

    // ---------------- Goals ----------------

    public static ItemView<GoalItem> goals() {
        GoalCRUD crud = new GoalCRUD();
        ItemView<GoalItem> view = new ItemView<>("Goals", "Bigger things you're working toward.",
                "No goals yet. Click \"+ Add\" to set one.",
                () -> reader.getGoals(Session.currentUserId));

        view.column("Goal", GoalItem::name, 170)
            .column("Description", GoalItem::desc, 240)
            .column("Target date", GoalItem::dueDate, 100)
            .column("Status", GoalItem::status, 100)
            .column("When", g -> isDone(g.status()) ? "" : time.describeDue(g.dueDate()), 130)
            .highlightWhen(g -> !isDone(g.status()) && time.isOverdue(g.dueDate()))
            .fadeWhen(g -> isDone(g.status()))
            .onAdd(() -> goalForm("New goal", null).ifPresent(f ->
                    crud.createGoal(f.get("Name"), f.get("Description"), f.get("Target date"), f.get("Status"), Session.currentUserId)))
            .onEdit(g -> goalForm("Edit goal", g).ifPresent(f ->
                    crud.updateGoal(g.id(), f.get("Name"), f.get("Description"), f.get("Target date"), f.get("Status"))))
            .button("Mark complete", g ->
                    crud.updateGoal(g.id(), g.name(), g.desc(), g.dueDate(), "Completed"))
            .onDelete(g -> crud.deleteGoal(g.id()), GoalItem::name);
        return view.refresh();
    }

    private static Optional<Map<String, String>> goalForm(String title, GoalItem g) {
        return new FormDialog(title)
                .text("Name", g == null ? "" : g.name(), true)
                .area("Description", g == null ? "" : g.desc())
                .date("Target date", g == null ? "" : g.dueDate(), true)
                .choice("Status", STATUSES, g == null ? "Not Started" : g.status())
                .show();
    }

    // ---------------- Events ----------------

    public static ItemView<EventItem> events() {
        EventCRUD crud = new EventCRUD();
        ItemView<EventItem> view = new ItemView<>("Events", "Appointments, classes, plans.",
                "No events yet. Click \"+ Add\" to schedule one.",
                () -> reader.getEvents(Session.currentUserId));

        view.column("Event", EventItem::name, 180)
            .column("Description", EventItem::desc, 280)
            .column("Date", EventItem::date, 100)
            .column("When", e -> time.describeEvent(e.date()), 120)
            .fadeWhen(e -> time.isOverdue(e.date())) // past events go grey
            .onAdd(() -> eventForm("New event", null).ifPresent(f ->
                    crud.createEvent(f.get("Name"), f.get("Description"), f.get("Date"), Session.currentUserId)))
            .onEdit(e -> eventForm("Edit event", e).ifPresent(f ->
                    crud.updateEvent(e.id(), f.get("Name"), f.get("Description"), f.get("Date"))))
            .onDelete(e -> crud.deleteEvent(e.id()), EventItem::name);
        return view.refresh();
    }

    private static Optional<Map<String, String>> eventForm(String title, EventItem e) {
        return new FormDialog(title)
                .text("Name", e == null ? "" : e.name(), true)
                .area("Description", e == null ? "" : e.desc())
                .date("Date", e == null ? time.getToday() : e.date(), true)
                .show();
    }

    // ---------------- Notes ----------------

    public static ItemView<NoteItem> notes() {
        NoteCRUD crud = new NoteCRUD();
        ItemView<NoteItem> view = new ItemView<>("Notes", "Double-click a note to open it.",
                "No notes yet. Click \"+ Add\" to write one.",
                () -> reader.getNotes(Session.currentUserId));

        view.column("Title", NoteItem::name, 200)
            .column("Note", n -> preview(n.content()), 480)
            .onAdd(() -> noteForm("New note", null).ifPresent(f ->
                    crud.createNote(f.get("Title"), f.get("Content"), Session.currentUserId)))
            .onEdit(n -> noteForm("Edit note", n).ifPresent(f ->
                    crud.updateNote(n.id(), f.get("Title"), f.get("Content"))))
            .onDelete(n -> crud.deleteNote(n.id()), NoteItem::name);
        return view.refresh();
    }

    private static Optional<Map<String, String>> noteForm(String title, NoteItem n) {
        return new FormDialog(title)
                .text("Title", n == null ? "" : n.name(), true)
                .area("Content", n == null ? "" : n.content(), 14)
                .show();
    }

    // ---------------- Reminders ----------------

    public static ItemView<ReminderItem> reminders() {
        RemindersCRUD crud = new RemindersCRUD();
        ItemView<ReminderItem> view = new ItemView<>("Reminders", "Pending reminders pop up when you log in on or after their date.",
                "No reminders yet. Click \"+ Add\" to create one.",
                () -> reader.getReminders(Session.currentUserId));

        view.column("Reminder", ReminderItem::desc, 300)
            .column("Date", ReminderItem::date, 100)
            .column("Status", ReminderItem::status, 90)
            .column("When", r -> isDone(r.status()) ? "" : time.describeDue(r.date()), 130)
            .highlightWhen(r -> !isDone(r.status()) && time.isDueNow(r.date()))
            .fadeWhen(r -> isDone(r.status()))
            .onAdd(() -> reminderForm("New reminder", null).ifPresent(f ->
                    crud.createReminder(f.get("Reminder"), f.get("Date"), f.get("Status"), Session.currentUserId)))
            .onEdit(r -> reminderForm("Edit reminder", r).ifPresent(f ->
                    crud.updateReminder(r.id(), f.get("Reminder"), f.get("Date"), f.get("Status"))))
            .button("Mark done", r ->
                    crud.updateReminder(r.id(), r.desc(), r.date(), "Done"))
            .onDelete(r -> crud.deleteReminder(r.id()), ReminderItem::desc);
        return view.refresh();
    }

    private static Optional<Map<String, String>> reminderForm(String title, ReminderItem r) {
        return new FormDialog(title)
                .text("Reminder", r == null ? "" : r.desc(), true)
                .date("Date", r == null ? time.getToday() : r.date(), true)
                .choice("Status", REMINDER_STATUSES, r == null ? "Pending" : r.status())
                .show();
    }

    // ---------------- Categories ----------------

    public static ItemView<CategoryItem> categories() {
        CategoryCRUD crud = new CategoryCRUD();
        ItemView<CategoryItem> view = new ItemView<>("Categories", "Labels like School, Work or Personal.",
                "No categories yet. Click \"+ Add\" to create one.",
                () -> reader.getCategories(Session.currentUserId));

        view.column("Category", CategoryItem::name, 200)
            .column("Description", CategoryItem::desc, 480)
            .onAdd(() -> categoryForm("New category", null).ifPresent(f ->
                    crud.createCategory(f.get("Name"), f.get("Description"), Session.currentUserId)))
            .onEdit(c -> categoryForm("Edit category", c).ifPresent(f ->
                    crud.updateCategory(c.id(), f.get("Name"), f.get("Description"))))
            .onDelete(c -> crud.deleteCategory(c.id()), CategoryItem::name);
        return view.refresh();
    }

    private static Optional<Map<String, String>> categoryForm(String title, CategoryItem c) {
        return new FormDialog(title)
                .text("Name", c == null ? "" : c.name(), true)
                .area("Description", c == null ? "" : c.desc())
                .show();
    }

    // ---------------- Files ----------------

    public static ItemView<FileItem> files() {
        FileCRUD crud = new FileCRUD();
        ItemView<FileItem> view = new ItemView<>("Files", "Shortcuts to files on this computer. The files themselves stay where they are.",
                "No files yet. Click \"+ Add\" to pick one.",
                () -> reader.getFiles(Session.currentUserId));

        view.column("Name", FileItem::name, 200)
            .column("Location", FileItem::path, 480);

        view.onAdd(() -> {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Choose a file to add");
                File picked = chooser.showOpenDialog(view.getScene().getWindow());
                if (picked != null) {
                    new FormDialog("Add file")
                            .text("Name", picked.getName(), true)
                            .text("Location", picked.getAbsolutePath(), true)
                            .show()
                            .ifPresent(f -> crud.insertFile(Session.currentUserId, f.get("Name"), f.get("Location")));
                }
            })
            .onEdit(file -> new FormDialog("Edit file")
                    .text("Name", file.name(), true)
                    .text("Location", file.path(), true)
                    .show()
                    .ifPresent(f -> crud.updateFile(file.id(), f.get("Name"), f.get("Location"))))
            .button("Open", Sections::openFile)
            .onDelete(file -> crud.deleteFile(file.id()), FileItem::name);
        return view.refresh();
    }

    private static void openFile(FileItem file) {
        File f = new File(file.path());
        if (!f.exists()) {
            Styles.message(Alert.AlertType.WARNING, "File not found",
                    "Couldn't find this file. It may have been moved or deleted:\n" + file.path());
            return;
        }
        VerityApp.openInSystem(f);
    }

    // ---------------- little helpers ----------------

    private static boolean isDone(String status) {
        return "Completed".equalsIgnoreCase(status) || "Done".equalsIgnoreCase(status);
    }

    // squishes a note down to one short line for the table
    private static String preview(String text) {
        if (text == null) return "";
        String oneLine = text.replace('\n', ' ').trim();
        return oneLine.length() > 90 ? oneLine.substring(0, 90) + "..." : oneLine;
    }
}
