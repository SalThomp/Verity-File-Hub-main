// one row from the tasks table. the UI uses these to show stuff in the tables
public record TaskItem(int id, String name, String desc, String dueDate, String status) {}
