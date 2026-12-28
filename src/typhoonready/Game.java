package typhoonready;

import java.util.List;
import java.util.Set;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import typhoonready.scenes.Scene;
import typhoonready.scenes.Scenes;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;

/**
 * Game: owns the screen (a JavaFX Canvas), runs one frame at a time, and switches scenes.
 * The window itself lives in GameWindow, so the game can also run without one (smoke test).
 */
public class Game {
    private static final Set<String> SCENES_NEEDING_STATE = Set.of(
            "before", "before_events", "during", "hazard", "after_events", "evaluation", "results", "lessons");

    private final Canvas screen = new Canvas(Config.WIDTH, Config.HEIGHT);
    private GameState state;
    private boolean running = true;
    private Scene scene;
    private String pending;
    private Runnable fullscreenToggle = () -> { };

    public Game() {
        goTo("title");
        switchScene();
    }

    public Canvas getScreen() {
        return screen;
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public Scene getScene() {
        return scene;
    }

    public boolean isRunning() {
        return running;
    }

    public void setFullscreenToggle(Runnable toggle) {
        this.fullscreenToggle = toggle;
    }

    /** Request a scene change. It happens at the end of the current frame. */
    public void goTo(String name) {
        if (!Scenes.SCENES.containsKey(name)) {
            throw new IllegalArgumentException("Unknown scene: " + name);
        }
        if (SCENES_NEEDING_STATE.contains(name) && state == null) {
            name = "setup";
        }
        pending = name;
    }

    private void switchScene() {
        String name = pending;
        pending = null;
        if (name.equals("title")) {
            state = null;
        }
        scene = Scenes.SCENES.get(name).apply(this);
        scene.onEnter();
    }

    public void quit() {
        running = false;
    }

    /** Run one frame: handle input, update, draw. */
    public void step(List<InputEvent> events, double dt) {
        for (InputEvent event : events) {
            if (event.type == InputEvent.Type.QUIT) {
                quit();
            } else if (event.isKey(KeyCode.F11)) {
                fullscreenToggle.run();
            } else {
                scene.handleEvent(event);
            }
        }
        scene.update(dt);
        GraphicsContext g = screen.getGraphicsContext2D();
        g.save();
        // Clearing the whole canvas also empties JavaFX's queue of drawing commands for the old frame.
        g.clearRect(0, 0, Config.WIDTH, Config.HEIGHT);
        Draw.applyQuality(g);
        scene.draw(g);
        g.restore();
        if (pending != null) {
            switchScene();
        }
    }
}
