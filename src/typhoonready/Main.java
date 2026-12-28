package typhoonready;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Typhoon Ready: entry point. Main extends JavaFX's Application class; JavaFX calls start()
 * on the JavaFX Application Thread with the primary Stage (the window).
 * Run with:  run.bat   (or see the README for the java command line)
 */
public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Thread.currentThread().setUncaughtExceptionHandler((t, ex) -> reportCrash(ex, stage));
        try {
            new GameWindow(stage, new Game()).start();
        } catch (RuntimeException | Error ex) {
            reportCrash(ex, stage);
        }
    }

    /** Last-resort handler: log the crash and tell the player where to find it. */
    public static void reportCrash(Throwable ex, Window owner) {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(Config.ERROR_LOG), StandardCharsets.UTF_8))) {
            ex.printStackTrace(out);
        } catch (IOException ignored) {
            // nothing else we can do
        }
        System.err.println("Typhoon Ready crashed. Details were saved to " + Config.ERROR_LOG);
        ex.printStackTrace();
        try {
            // showAndWait() is not allowed while JavaFX is animating, so show the dialog on the next pulse.
            Platform.runLater(() -> {
                try {
                    Alert alert = new Alert(Alert.AlertType.ERROR,
                            "Something went wrong. See " + Config.ERROR_LOG + " for details.");
                    alert.setTitle("Typhoon Ready");
                    alert.setHeaderText(null);
                    if (owner != null && owner.isShowing()) {
                        alert.initOwner(owner);
                    }
                    alert.showAndWait();
                } finally {
                    Platform.exit();
                    System.exit(1);
                }
            });
        } catch (RuntimeException notRunning) {
            // the JavaFX toolkit is not running: just quit
            System.exit(1);
        }
    }
}
