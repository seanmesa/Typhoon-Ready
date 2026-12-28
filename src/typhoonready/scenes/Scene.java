package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;
import java.util.List;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.ui.Button;
import typhoonready.ui.ConfirmModal;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Modal;
import typhoonready.ui.Toast;

/** Abstract Scene. Every screen in the game is a subclass (polymorphism through the Scene interface). */
public abstract class Scene {
    protected final Game game;
    protected Modal modal;
    protected List<Toast> toasts = new ArrayList<>();
    protected List<Button> buttons = new ArrayList<>();

    protected Scene(Game game) {
        this.game = game;
    }

    /** Whether Esc asks to return to the main menu. */
    protected boolean allowMenu() {
        return true;
    }

    public GameState state() {
        return game.getState();
    }

    public Modal getModal() {
        return modal;
    }

    public void setModal(Modal modal) {
        this.modal = modal;
    }

    public List<Button> getButtons() {
        return buttons;
    }

    // -- framework hooks called by Game -------------------------------------------------
    public void handleEvent(InputEvent event) {
        if (modal != null) {
            Modal current = modal;
            current.handleEvent(event);
            if (current.isClosed() && modal == current) {
                modal = null;
            }
            return;
        }
        if (event.isKey(KeyCode.ESCAPE) && allowMenu()) {
            openModal(new ConfirmModal("Back to the menu?", "You will lose your progress in this game.",
                    () -> game.goTo("title"), "Yes, menu", "Keep playing"));
            return;
        }
        for (Button button : new ArrayList<>(buttons)) {
            if (button.handleEvent(event)) {
                return;
            }
        }
        onEvent(event);
    }

    public void update(double dt) {
        if (modal != null) {
            modal.update(dt);
        }
        for (Toast t : toasts) {
            t.update(dt);
        }
        toasts.removeIf(t -> !t.isAlive());
        tick(dt);
    }

    public void draw(GraphicsContext g) {
        render(g);
        for (Button button : buttons) {
            button.draw(g);
        }
        renderOverlay(g);
        int start = Math.max(0, toasts.size() - 3);
        List<Toast> recent = toasts.subList(start, toasts.size());
        for (int i = 0; i < recent.size(); i++) {
            recent.get(recent.size() - 1 - i).draw(g, i);
        }
        if (modal != null) {
            modal.draw(g);
        }
    }

    // -- helpers ----------------------------------------------------------------------
    public void openModal(Modal m) {
        modal = m;
    }

    public void toast(String text, Color color) {
        toasts.add(new Toast(text, color));
    }

    public void toast(String text) {
        toast(text, Config.DANGER);
    }

    // -- subclass API -----------------------------------------------------------------
    /** Called once when the scene becomes active. */
    public void onEnter() {
    }

    /** Input not handled by buttons or modals. */
    protected void onEvent(InputEvent event) {
    }

    /** Per-frame logic. */
    protected void tick(double dt) {
    }

    /** Drawn above buttons but below modals. */
    protected void renderOverlay(GraphicsContext g) {
    }

    /** Draw the scene. */
    protected abstract void render(GraphicsContext g);
}
