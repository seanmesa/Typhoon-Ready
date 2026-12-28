package typhoonready;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import typhoonready.ui.Art;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;

/**
 * The game window (a JavaFX Stage). It turns JavaFX input into InputEvents, runs Game.step() once per
 * frame with an AnimationTimer, and scales the 1280 x 720 game canvas to fit the window (with black bars).
 */
public class GameWindow {
    private final Game game;
    private final Stage stage;
    private final Canvas canvas;
    private final StackPane root;
    private final List<InputEvent> events = new ArrayList<>();
    private final AnimationTimer timer;
    private long last = -1;

    public GameWindow(Stage stage, Game game) {
        this.game = game;
        this.stage = stage;
        this.canvas = game.getScreen();

        root = new StackPane(canvas);
        root.setBackground(Background.fill(Color.BLACK));
        root.setMinSize(0, 0);
        // Keep the canvas scaled to the window; StackPane keeps it centered (letterboxing).
        root.widthProperty().addListener((obs, oldV, newV) -> rescale());
        root.heightProperty().addListener((obs, oldV, newV) -> rescale());

        double[] size = initialSize();
        Scene scene = new Scene(root, size[0], size[1], Color.BLACK);
        scene.setOnKeyPressed(e -> {
            events.add(InputEvent.keyDown(e.getCode()));
            e.consume();
        });
        // Mouse coordinates on the canvas are already in game coordinates (1280 x 720),
        // because JavaFX undoes the node's scale transform for us.
        canvas.setOnMousePressed(e -> events.add(InputEvent.mouseDown(button(e), (int) e.getX(), (int) e.getY())));
        canvas.setOnMouseReleased(e -> events.add(InputEvent.mouseUp(button(e), (int) e.getX(), (int) e.getY())));
        canvas.setOnMouseMoved(e -> events.add(InputEvent.mouseMotion((int) e.getX(), (int) e.getY())));
        canvas.setOnMouseDragged(e -> events.add(InputEvent.mouseMotion((int) e.getX(), (int) e.getY())));
        canvas.setOnScroll(e -> {
            if (e.getDeltaY() != 0) {
                events.add(InputEvent.mouseWheel(e.getDeltaY() > 0 ? 1 : -1));
            }
        });

        stage.setTitle(Config.TITLE);
        stage.getIcons().add(icon());
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);   // Esc belongs to the game
        stage.setOnCloseRequest(e -> {
            e.consume();
            events.add(InputEvent.quit());
        });
        game.setFullscreenToggle(() -> stage.setFullScreen(!stage.isFullScreen()));

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frame(now);
            }
        };
    }

    private static int button(MouseEvent e) {
        if (e.getButton() == MouseButton.SECONDARY) {
            return InputEvent.RIGHT;
        }
        if (e.getButton() == MouseButton.MIDDLE) {
            return InputEvent.MIDDLE;
        }
        return InputEvent.LEFT;
    }

    private static double[] initialSize() {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double scale = Math.min(1.0, Math.min(screen.getWidth() * 0.92 / Config.WIDTH,
                screen.getHeight() * 0.88 / Config.HEIGHT));
        return new double[]{Config.WIDTH * scale, Config.HEIGHT * scale};
    }

    private static Image icon() {
        Canvas c = new Canvas(64, 64);
        GraphicsContext g = c.getGraphicsContext2D();
        Draw.applyQuality(g);
        Draw.fillRect(g, Config.STORM, 0, 0, 64, 64, 14);
        Art.typhoonSymbol(g, 32, 32, 24, 0.0, Config.SUN);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return c.snapshot(params, null);
    }

    private void rescale() {
        double s = Math.min(root.getWidth() / Config.WIDTH, root.getHeight() / Config.HEIGHT);
        if (s > 0) {
            canvas.setScaleX(s);
            canvas.setScaleY(s);
        }
    }

    public void start() {
        stage.show();
        rescale();
        timer.start();
    }

    /** One frame of the game loop. */
    private void frame(long now) {
        double dt = last < 0 ? 1.0 / Config.FPS : Math.min((now - last) / 1_000_000_000.0, 0.05);
        last = now;
        List<InputEvent> batch = new ArrayList<>(events);
        events.clear();
        try {
            game.step(batch, dt);
        } catch (RuntimeException | Error ex) {
            timer.stop();
            Main.reportCrash(ex, stage);
            return;
        }
        if (!game.isRunning()) {
            timer.stop();
            stage.close();
            Platform.exit();
        }
    }
}
