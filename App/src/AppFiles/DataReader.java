import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// all the "read" stuff the UI needs. the CRUD classes can create/update/delete,
// but nothing actually pulled rows back OUT of the database, so that's what this is for.
// everything in here only grabs rows for whoever's logged in
public class DataReader {
    private static final String URL = "jdbc:sqlite:Verity.db";

    // ---------- users / login ----------

    // checks username + password. gives back the user's id if it matches, -1 if it doesn't
    public int login(String userName, String passWord) {
        String sql = "SELECT Id FROM users WHERE userN = ? AND passW = ?;";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            pstmt.setString(2, passWord);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error:" + e.getMessage());
        }
        return -1;
    }

    // true if somebody already took this username (the sign-up screen uses it)
    public boolean usernameExists(String userName) {
        String sql = "SELECT 1 FROM users WHERE userN = ?;";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database Error:" + e.getMessage());
        }
        return false;
    }

    // ---------- lists for each section ----------

    public List<TaskItem> getTasks(int userId) {
        return query("SELECT id, taskName, taskDesc, taskDueDate, taskStatus FROM tasks WHERE userId = ? ORDER BY taskDueDate;",
                userId, rs -> new TaskItem(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
    }

    public List<EventItem> getEvents(int userId) {
        return query("SELECT id, eventName, eventDesc, eventDate FROM events WHERE userId = ? ORDER BY eventDate;",
                userId, rs -> new EventItem(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    public List<NoteItem> getNotes(int userId) {
        return query("SELECT id, noteName, noteContent FROM notes WHERE userId = ? ORDER BY id DESC;",
                userId, rs -> new NoteItem(rs.getInt(1), rs.getString(2), rs.getString(3)));
    }

    public List<GoalItem> getGoals(int userId) {
        return query("SELECT id, goalName, goalDesc, goalDueDate, goalStatus FROM goals WHERE userId = ? ORDER BY goalDueDate;",
                userId, rs -> new GoalItem(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
    }

    public List<ReminderItem> getReminders(int userId) {
        return query("SELECT id, reminderDesc, reminderDate, reminderStatus FROM reminders WHERE userId = ? ORDER BY reminderDate;",
                userId, rs -> new ReminderItem(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    public List<CategoryItem> getCategories(int userId) {
        return query("SELECT id, categoryName, categoryDesc FROM categories WHERE userId = ? ORDER BY categoryName;",
                userId, rs -> new CategoryItem(rs.getInt(1), rs.getString(2), rs.getString(3)));
    }

    public List<FileItem> getFiles(int userId) {
        return query("SELECT id, fileName, filePath FROM files WHERE userId = ? ORDER BY fileName;",
                userId, rs -> new FileItem(rs.getInt(1), rs.getString(2), rs.getString(3)));
    }

    // ---------- helper everything above uses ----------

    // turns one database row into one object
    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    // runs a SELECT where the only ? is the user id, and throws every row into a list
    private <T> List<T> query(String sql, int userId, RowMapper<T> mapper) {
        List<T> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error:" + e.getMessage());
        }
        return results;
    }
}
