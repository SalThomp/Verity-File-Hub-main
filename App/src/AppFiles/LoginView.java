import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// log in / sign up screen. once someone's logged in it calls onLoggedIn
public class LoginView extends StackPane {
    private final DataReader reader = new DataReader();
    private final UserCRUD userCRUD = new UserCRUD();

    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final Label error = new Label();
    private final Label subtitle = new Label();
    private final Button mainButton = new Button();
    private final Button switchButton = new Button();
    private boolean signUpMode = false;
    private final Runnable onLoggedIn;

    public LoginView(Runnable onLoggedIn) {
        this.onLoggedIn = onLoggedIn;
        getStyleClass().add("login-background");

        Label title = new Label("Verity");
        title.getStyleClass().add("login-title");
        subtitle.getStyleClass().add("subtitle");

        username.setPromptText("Username");
        password.setPromptText("Password");
        confirm.setPromptText("Confirm password");
        error.getStyleClass().add("error");
        error.setWrapText(true);

        mainButton.getStyleClass().add("primary");
        mainButton.setMaxWidth(Double.MAX_VALUE);
        mainButton.setDefaultButton(true); // so hitting Enter works
        mainButton.setOnAction(e -> submit());

        switchButton.getStyleClass().add("link-button");
        switchButton.setOnAction(e -> setMode(!signUpMode));

        VBox card = new VBox(12, title, subtitle, username, password, confirm, error, mainButton, switchButton);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxSize(360, VBox.USE_PREF_SIZE);
        card.setPrefWidth(360);
        switchButton.setMaxWidth(Double.MAX_VALUE);

        getChildren().add(card);
        setAlignment(Pos.CENTER);
        setMode(false);
    }

    private void setMode(boolean signUp) {
        signUpMode = signUp;
        subtitle.setText(signUp ? "Create your planner account" : "Log in to your planner");
        mainButton.setText(signUp ? "Create account" : "Log in");
        switchButton.setText(signUp ? "Already have an account? Log in" : "New here? Create an account");
        confirm.setVisible(signUp);
        confirm.setManaged(signUp);
        confirm.clear();
        error.setText("");
        username.requestFocus();
    }

    private void submit() {
        String user = username.getText().trim();
        String pass = password.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            error.setText("Enter a username and password.");
            return;
        }

        if (signUpMode) {
            if (!pass.equals(confirm.getText())) {
                error.setText("Passwords don't match.");
                return;
            }
            if (reader.usernameExists(user)) {
                error.setText("That username is already taken.");
                return;
            }
            userCRUD.createUser(user, pass);
        }

        int id = reader.login(user, pass);
        if (id == -1) {
            error.setText(signUpMode
                    ? "Couldn't create the account. Check the console for a database error."
                    : "Wrong username or password.");
            return;
        }

        Session.logIn(id, user);
        password.clear();
        confirm.clear();
        onLoggedIn.run();
    }
}
