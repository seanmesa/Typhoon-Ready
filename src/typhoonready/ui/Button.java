package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import typhoonready.Config;

/** A clickable button with an optional keyboard shortcut. */
public class Button {
    private Rect rect;
    private String text;
    private final Runnable onClick;
    private final Color color;
    private final Color textColor;
    private final int size;
    private final boolean bold;
    private final String style;     // "solid" or "outline"
    private boolean enabled = true;
    private final int radius;
    private final KeyCode hotkey;   // keyboard shortcut, or null
    private boolean hover;

    public Button(Rect rect, String text, Runnable onClick, Color color, Color textColor, int size, String style,
                  Integer radius, KeyCode hotkey) {
        this.rect = rect;
        this.text = text;
        this.onClick = onClick;
        this.color = color;
        this.textColor = textColor;
        this.size = size;
        this.bold = true;
        this.style = style;
        this.radius = radius == null ? rect.h / 2 : radius;
        this.hotkey = hotkey;
    }

    // Convenience constructors for the common cases --------------------------------------
    public Button(Rect rect, String text, Runnable onClick, Color color) {
        this(rect, text, onClick, color, Config.WHITE, 20, "solid", null, null);
    }

    public Button(Rect rect, String text, Runnable onClick, Color color, KeyCode hotkey) {
        this(rect, text, onClick, color, Config.WHITE, 20, "solid", null, hotkey);
    }

    public static Button outline(Rect rect, String text, Runnable onClick, Color color, KeyCode hotkey) {
        return new Button(rect, text, onClick, color, Config.WHITE, 20, "outline", null, hotkey);
    }

    public Rect getRect() {
        return rect;
    }

    public void setRect(Rect rect) {
        this.rect = rect;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Returns true when the event was used by this button. */
    public boolean handleEvent(InputEvent event) {
        if (!enabled) {
            return false;
        }
        if (event.type == InputEvent.Type.MOUSE_MOTION) {
            hover = rect.contains(event.x, event.y);
        } else if (event.isClick(InputEvent.LEFT) && rect.contains(event.x, event.y)) {
            click();
            return true;
        } else if (hotkey != null && event.isKey(hotkey)) {
            click();
            return true;
        }
        return false;
    }

    public void click() {
        if (onClick != null) {
            onClick.run();
        }
    }

    public void draw(GraphicsContext g) {
        Rect r = hover && enabled ? rect.move(0, -2) : rect;
        Color tc;
        if (style.equals("solid")) {
            Color base = enabled ? color : Colors.rgb(200, 204, 210);
            Draw.fillRect(g, Draw.darken(base, 0.25), r.move(0, 4), radius);
            Draw.fillRect(g, hover ? Draw.lighten(base, 0.1) : base, r, radius);
            tc = enabled ? textColor : Config.MUTED;
        } else {
            Draw.fillRect(g, style.equals("outline") ? Config.WHITE : color, r, radius);
            Draw.strokeRect(g, color, r, 3, radius);
            tc = color;
        }
        Draw.text(g, text, r.centerX(), r.centerY(), size, tc, bold, "center");
    }
}
