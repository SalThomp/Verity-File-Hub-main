import java.io.File;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.scene.Scene;
import javafx.stage.Stage;

// the actual JavaFX app: one window that flips between the login screen and the main screen.
// don't run this one directly, run Main (Main.java says why)
public class VerityApp extends Application {
    private static HostServices hostServices;
    private Scene scene;

    @Override
    public void start(Stage stage) {
        hostServices = getHostServices();

        scene = new Scene(new LoginView(this::showMain), 1100, 700);
        Styles.apply(scene);

        stage.setTitle("Verity");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private void showLogin() {
        Session.logOut();
        scene.setRoot(new LoginView(this::showMain));
    }

    private void showMain() {
        scene.setRoot(new MainView(this::showLogin));
    }

    // opens a file in whatever program the computer normally uses (Files > Open uses this)
    public static void openInSystem(File file) {
        if (hostServices != null) {
            hostServices.showDocument(file.toURI().toString());
        }
    }
}
