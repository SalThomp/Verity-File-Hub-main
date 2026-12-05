import javafx.application.Application;

//Note (Sal): Find some way to make the unique user id static/auto-applied to all tables
//So that the user doesn't have to manually input it for every table entry
//this would also make the possibility of having multiple users on the same database easier
//  -> UI: done! Session.currentUserId gets set at login and every screen passes it automatically

//Note (Sal): Confirmed that the database is being created and initialized correctly
//And that data saved to tables remains after the program is closed and reopened

//Note (Sal): Currently, value changes/information updates/deletions are controlled entirely by numerical values
//I don't know enough about GUI design to know how or if things need to be changed for adaptability, but for now it works
//Let me know if anything needs to be adjusted or updated for GUI compatibility
//  -> UI: the number ids work fine as-is. each table row remembers its id and Edit/Delete pass it to your methods

//Note (Fiku): If this have any problem, try changing your javafx to c\ directly. That seemed to helped tell vscode where it is.

public class Main {
    public static void main(String[] args) {
        // Initializes the database if it does not already exist on local machine
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initializeDatabase();

        // opens the app window. launching from here (since Main doesn't extend Application)
        // dodges the annoying "JavaFX runtime components are missing" error
        Application.launch(VerityApp.class, args);
    }
}
