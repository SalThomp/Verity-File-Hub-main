import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Locale;

// heads up: dates get saved in the database as "YYYY-MM-DD" text (that's what the date picker gives us).
// "YYYY-MM-DD HH:MM" works too, it just ignores the time part when comparing
public class TimeDateTracker {
    public TimeDateTracker() {
    }

    // Method to get current date and time from system (only for showing on screen - don't save this format to the db)
    public String getCurrentDateTime() {
        Date date = new java.util.Date();
        return date.toString();
    }

    // today's date in the same format as the db, like "2026-12-04"
    public String getToday() {
        return LocalDate.now().toString();
    }

    // Method to get current month from system (for Calender implementation). gives the month name now, like "December"
    public String getMonth() {
        return LocalDate.now().getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault());
    }

    // turns a "YYYY-MM-DD" string into a LocalDate. gives back null if it's not a real date
    public LocalDate parseDate(String text) {
        if (text == null || text.trim().length() < 10) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim().substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    // compares two dates: negative = first one's earlier, 0 = same day (or one's unreadable), positive = first one's later
    public int compareDateTime(String dateTime1, String dateTime2) {
        LocalDate d1 = parseDate(dateTime1);
        LocalDate d2 = parseDate(dateTime2);
        if (d1 == null || d2 == null) {
            return 0;
        }
        return d1.compareTo(d2);
    }

    // how many days until the date (negative = already passed). null if the date's unreadable
    public Long daysUntil(String date) {
        LocalDate d = parseDate(date);
        if (d == null) {
            return null;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), d);
    }

    // true if the date already passed
    public boolean isOverdue(String date) {
        Long days = daysUntil(date);
        return days != null && days < 0;
    }

    // true if it's today or earlier (reminder pop-ups use this)
    public boolean isDueNow(String date) {
        Long days = daysUntil(date);
        return days != null && days <= 0;
    }

    // true if the date is somewhere between today and X days from now
    public boolean isWithinDays(String date, int days) {
        Long d = daysUntil(date);
        return d != null && d >= 0 && d <= days;
    }

    // readable text for the UI like "Overdue by 2 days", "Due today", "Due in 5 days"
    public String describeDue(String date) {
        Long d = daysUntil(date);
        if (d == null) return "";
        if (d < -1) return "Overdue by " + (-d) + " days";
        if (d == -1) return "Overdue by 1 day";
        if (d == 0) return "Due today";
        if (d == 1) return "Due tomorrow";
        return "Due in " + d + " days";
    }

    // same thing but for events: "Today", "Tomorrow", "In 3 days", "3 days ago"
    public String describeEvent(String date) {
        Long d = daysUntil(date);
        if (d == null) return "";
        if (d < -1) return (-d) + " days ago";
        if (d == -1) return "Yesterday";
        if (d == 0) return "Today";
        if (d == 1) return "Tomorrow";
        return "In " + d + " days";
    }
}
