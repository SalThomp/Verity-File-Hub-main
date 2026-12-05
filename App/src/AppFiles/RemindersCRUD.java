import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;


public class RemindersCRUD {

    public RemindersCRUD() {
    }

    // UI fix: there's no reminderName column, and the date one is reminderDate (not reminderDueDate).
    // the SQL also had 5 ?s for only 4 values. both statements match the table now

    // Creates new reminder in database with chosen reminder description, due date, status, and places it under specific user id
    public void createReminder(String reminderDesc, String reminderDueDate, String reminderStatus, int userId) {
        String url = "jdbc:sqlite:Verity.db";
        String insertReminder = "INSERT INTO reminders (reminderDesc, reminderDate, reminderStatus, userId) VALUES (?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(insertReminder)) {
            pstmt.setString(1, reminderDesc);
            pstmt.setString(2, reminderDueDate);
            pstmt.setString(3, reminderStatus);
            pstmt.setInt(4, userId);
            pstmt.executeUpdate();

        //Catches any error that might be caused from the above statements
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Updates reminder info in database using unique id, might need to be adjusted to allow changes to individual fields at user discretion
    public void updateReminder(int reminderId, String newReminderDesc, String newReminderDueDate, String newReminderStatus) {
        String url = "jdbc:sqlite:Verity.db";
        String updateReminder = "UPDATE reminders SET reminderDesc = ?, reminderDate = ?, reminderStatus = ? WHERE id = ?;";

        try (Connection conn = DriverManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(updateReminder)) {
            pstmt.setString(1, newReminderDesc);
            pstmt.setString(2, newReminderDueDate);
            pstmt.setString(3, newReminderStatus);
            pstmt.setInt(4, reminderId);
            pstmt.executeUpdate();

        //Catches any error that might be caused from the above statements
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Deletes reminder from database using unique id number
    public void deleteReminder(int reminderId) {
        String url = "jdbc:sqlite:Verity.db";
        String deleteReminder = "DELETE FROM reminders WHERE id = ?;";

        try (Connection conn = DriverManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(deleteReminder)) {
            pstmt.setInt(1, reminderId);
            pstmt.executeUpdate();

        //Catches any error that might be caused from the above statements
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

}
