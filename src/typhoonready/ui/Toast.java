package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;

import typhoonready.Config;

/** A short message that pops up at the bottom of the screen and fades away. */
public class Toast {
    private final String text;
    private final Color color;
    private double time;

    public Toast(String text, Color color, double seconds) {
        this.text = text;
        this.color = color;
        this.time = seconds;
    }

    public Toast(String text, Color color) {
        this(text, color, 2.6);
    }

    public boolean isAlive() {
        return time > 0;
    }

    public void update(double dt) {
        time -= dt;
    }

    public void draw(GraphicsContext g, int index) {
        Rect rect = Draw.measure(text, Config.WIDTH / 2, Config.HEIGHT - 24 - index * 54, 18, true, "midbottom");
        Rect box = rect.inflate(36, 20);
        int alpha = Math.max(0, Math.min(255, (int) (time * 400)));
        Draw.withOpacity(g, alpha, () -> {
            Draw.fillRect(g, color, box, box.h / 2);
            Draw.text(g, text, box.centerX(), box.centerY(), 18, Config.WHITE, true, "center");
        });
    }
}
