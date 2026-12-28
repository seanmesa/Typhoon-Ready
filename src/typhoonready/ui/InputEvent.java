package typhoonready.ui;

import javafx.scene.input.KeyCode;

/**
 * One input event (quit, key, mouse). JavaFX event handlers turn their events into these, and the game
 * processes them once per frame, just like pygame.event.get().
 */
public final class InputEvent {
    public enum Type { QUIT, KEY_DOWN, MOUSE_MOTION, MOUSE_DOWN, MOUSE_UP, MOUSE_WHEEL }

    public static final int LEFT = 1;
    public static final int MIDDLE = 2;
    public static final int RIGHT = 3;

    public final Type type;
    public final KeyCode key; // JavaFX key code for KEY_DOWN, otherwise null
    public final int button;   // 1 = left, 2 = middle, 3 = right for MOUSE_DOWN
    public final int x;        // mouse position in game coordinates (1280 x 720)
    public final int y;
    public final int wheelY;   // +1 = wheel up, -1 = wheel down

    private InputEvent(Type type, KeyCode key, int button, int x, int y, int wheelY) {
        this.type = type;
        this.key = key;
        this.button = button;
        this.x = x;
        this.y = y;
        this.wheelY = wheelY;
    }

    public static InputEvent quit() {
        return new InputEvent(Type.QUIT, null, 0, 0, 0, 0);
    }

    public static InputEvent keyDown(KeyCode key) {
        return new InputEvent(Type.KEY_DOWN, key, 0, 0, 0, 0);
    }

    public static InputEvent mouseMotion(int x, int y) {
        return new InputEvent(Type.MOUSE_MOTION, null, 0, x, y, 0);
    }

    public static InputEvent mouseDown(int button, int x, int y) {
        return new InputEvent(Type.MOUSE_DOWN, null, button, x, y, 0);
    }

    public static InputEvent mouseUp(int button, int x, int y) {
        return new InputEvent(Type.MOUSE_UP, null, button, x, y, 0);
    }

    public static InputEvent mouseWheel(int wheelY) {
        return new InputEvent(Type.MOUSE_WHEEL, null, 0, 0, 0, wheelY);
    }

    public boolean isKey(KeyCode code) {
        return type == Type.KEY_DOWN && key == code;
    }

    public boolean isRelease(int whichButton) {
        return type == Type.MOUSE_UP && button == whichButton;
    }

    public boolean isClick(int whichButton) {
        return type == Type.MOUSE_DOWN && button == whichButton;
    }
}
