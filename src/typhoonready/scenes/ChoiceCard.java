package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;

import typhoonready.ui.Colors;
import typhoonready.Config;
import typhoonready.models.Choice;
import typhoonready.ui.Draw;
import typhoonready.ui.Rect;

/** One answer button on an event card (A, B, C, D). Locked choices show what is missing. */
public class ChoiceCard {
    private final Rect rect;
    private final int index;
    private final Choice choice;
    private final boolean available;
    private final String reason;
    private boolean hover = false;

    public ChoiceCard(Rect rect, int index, Choice choice, boolean available, String reason) {
        this.rect = rect;
        this.index = index;
        this.choice = choice;
        this.available = available;
        this.reason = reason;
    }

    public static int heightFor(String text, int width) {
        return Math.max(58, Draw.paragraphHeight(text, width - 76, 17) + 26);
    }

    public Rect getRect() {
        return rect;
    }

    public int getIndex() {
        return index;
    }

    public Choice getChoice() {
        return choice;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getReason() {
        return reason;
    }

    public void setHover(boolean hover) {
        this.hover = hover;
    }

    public void draw(GraphicsContext g) {
        Rect r = hover && available ? rect.move(0, -2) : rect;
        Color badge;
        if (available) {
            Draw.fillRect(g, Config.CARD, r, 12);
            Draw.strokeRect(g, hover ? Config.INFO : Config.LINE, r, 3, 12);
            badge = Config.INFO;
        } else {
            Draw.fillRect(g, Config.LOCKED, r, 12);
            Draw.strokeRect(g, Config.LINE, r, 2, 12);
            badge = Colors.rgb(190, 195, 202);
        }
        Draw.fillCircle(g, badge, r.left() + 28, r.top() + 28, 16);
        Draw.text(g, String.valueOf("ABCD".charAt(index)), r.left() + 28, r.top() + 28, 17, Config.WHITE, true, "center");
        int y = Draw.paragraph(g, choice.getText(), new Rect(r.left() + 56, r.top() + 13, r.w - 76, r.h), 17,
                available ? Config.INK : Config.MUTED);
        if (!available) {
            Draw.lock(g, r.right() - 20, r.top() + 20, 12);
            Draw.text(g, reason, r.left() + 56, y - 2, 13, Config.DANGER, true);
        }
    }
}
