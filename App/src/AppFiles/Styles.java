import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;

// all the styling lives here as CSS so there's no separate .css file to lose or mess up the path for.
// want different colors? the main teal is #2f7d6d and the sidebar is #22303c, just change them below
public class Styles {

    private static final String CSS = """
        .root {
            -fx-font-family: "Segoe UI", "Helvetica Neue", "Arial", sans-serif;
            -fx-font-size: 13px;
            -fx-background-color: #f6f5f2;
        }

        /* ---------- Sidebar ---------- */
        .sidebar {
            -fx-background-color: #22303c;
            -fx-padding: 22 12 18 12;
            -fx-spacing: 4;
            -fx-pref-width: 190;
        }
        .app-name {
            -fx-text-fill: white;
            -fx-font-size: 22px;
            -fx-font-weight: bold;
            -fx-padding: 0 10 18 10;
        }
        .nav-button {
            -fx-background-color: transparent;
            -fx-text-fill: #c9d3dc;
            -fx-alignment: center-left;
            -fx-padding: 8 12 8 12;
            -fx-background-radius: 6;
            -fx-cursor: hand;
            -fx-font-size: 13.5px;
        }
        .nav-button:hover {
            -fx-background-color: #2e3f4d;
            -fx-text-fill: white;
        }
        .nav-button.active {
            -fx-background-color: #2f7d6d;
            -fx-text-fill: white;
            -fx-font-weight: bold;
        }
        .user-label {
            -fx-text-fill: #9fb0bf;
            -fx-padding: 0 10 4 10;
        }
        .logout-button {
            -fx-background-color: transparent;
            -fx-text-fill: #c9d3dc;
            -fx-border-color: #3d4f5e;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-cursor: hand;
        }
        .logout-button:hover {
            -fx-background-color: #2e3f4d;
            -fx-text-fill: white;
        }

        /* ---------- Pages ---------- */
        .page {
            -fx-padding: 26 28 26 28;
            -fx-spacing: 14;
        }
        .page-title {
            -fx-font-size: 22px;
            -fx-font-weight: bold;
            -fx-text-fill: #1d2731;
        }
        .subtitle {
            -fx-text-fill: #6b7680;
        }
        .muted {
            -fx-text-fill: #8a949c;
        }

        /* ---------- Buttons ---------- */
        .button {
            -fx-background-radius: 6;
            -fx-cursor: hand;
        }
        .primary {
            -fx-background-color: #2f7d6d;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-padding: 6 14 6 14;
        }
        .primary:hover {
            -fx-background-color: #276a5c;
        }
        .danger {
            -fx-text-fill: #b3261e;
        }

        /* ---------- Inputs ---------- */
        .text-field, .password-field, .text-area, .combo-box, .date-picker {
            -fx-background-radius: 6;
        }
        .search-field {
            -fx-pref-width: 220;
        }
        .error {
            -fx-text-fill: #b3261e;
        }

        /* ---------- Tables ---------- */
        .table-view {
            -fx-background-radius: 8;
            -fx-border-radius: 8;
            -fx-border-color: #e2e0da;
        }
        .table-row-cell.overdue {
            -fx-background-color: #fdecea;
        }
        .table-row-cell.overdue .table-cell {
            -fx-text-fill: #8c1d18;
        }
        .table-row-cell.overdue:selected {
            -fx-background-color: #d9827a;
        }
        .table-row-cell.overdue:selected .table-cell {
            -fx-text-fill: white;
        }
        .table-row-cell.done .table-cell {
            -fx-text-fill: #8a949c;
        }

        /* ---------- Today page cards ---------- */
        .card {
            -fx-background-color: white;
            -fx-background-radius: 10;
            -fx-border-color: #e2e0da;
            -fx-border-radius: 10;
            -fx-padding: 16 18 16 18;
            -fx-spacing: 6;
        }
        .card-title {
            -fx-font-weight: bold;
            -fx-font-size: 14.5px;
            -fx-text-fill: #1d2731;
            -fx-padding: 0 0 4 0;
        }
        .card-count {
            -fx-font-size: 28px;
            -fx-font-weight: bold;
            -fx-text-fill: #2f7d6d;
        }
        .card-count.warn {
            -fx-text-fill: #b3261e;
        }
        .tag {
            -fx-background-color: #eef3f1;
            -fx-background-radius: 4;
            -fx-padding: 1 6 1 6;
            -fx-font-size: 11px;
            -fx-text-fill: #2f7d6d;
        }
        .tag.warn {
            -fx-background-color: #fdecea;
            -fx-text-fill: #b3261e;
        }

        /* ---------- Login ---------- */
        .login-background {
            -fx-background-color: linear-gradient(to bottom right, #22303c, #2f7d6d);
        }
        .login-card {
            -fx-background-color: white;
            -fx-background-radius: 12;
            -fx-padding: 34 36 30 36;
            -fx-spacing: 12;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 24, 0, 0, 6);
        }
        .login-title {
            -fx-font-size: 28px;
            -fx-font-weight: bold;
            -fx-text-fill: #1d2731;
        }
        .link-button {
            -fx-background-color: transparent;
            -fx-text-fill: #2f7d6d;
            -fx-underline: true;
            -fx-cursor: hand;
            -fx-padding: 2;
        }
        """;

    // little trick: JavaFX can load CSS straight from a "data:" URL, so no file path needed
    public static final String STYLESHEET =
            "data:text/css;base64," + Base64.getEncoder().encodeToString(CSS.getBytes(StandardCharsets.UTF_8));

    public static void apply(Scene scene) {
        scene.getStylesheets().add(STYLESHEET);
    }

    public static void apply(DialogPane pane) {
        pane.getStylesheets().add(STYLESHEET);
    }

    // pops up a message box (styled to match) and waits till they close it
    public static void message(Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(text);
        apply(alert.getDialogPane());
        alert.showAndWait();
    }

    // OK/Cancel pop-up. returns true if they hit OK
    public static boolean confirm(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(text);
        apply(alert.getDialogPane());
        return alert.showAndWait().filter(b -> b == javafx.scene.control.ButtonType.OK).isPresent();
    }
}
