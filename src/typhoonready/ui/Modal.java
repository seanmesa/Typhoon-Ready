package typhoonready.ui;

import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

import typhoonready.Config;

/** Base class for dialogs drawn over a scene. While open, it receives all input. */
public abstract class Modal {
    protected boolean closed = false;
    protected List<Button> buttons = new ArrayList<>();

    public void handleEvent(InputEvent event) {
        for (Button b : buttons) {
            if (b.handleEvent(event)) {
                return;
            }
        }
    }

    public void update(double dt) {
    }

    protected void dim(GraphicsContext g, int alpha) {
        Draw.shade(g, Config.BLACK, alpha, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
    }

    protected void dim(GraphicsContext g) {
        dim(g, 150);
    }

    public abstract void draw(GraphicsContext g);

    public void close() {
        closed = true;
    }

    public boolean isClosed() {
        return closed;
    }

    public List<Button> getButtons() {
        return buttons;
    }
}
