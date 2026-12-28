package typhoonready.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.function.Consumer;

import typhoonready.Config;

/**
 * Hazard check: describes one thing the player inspected and asks "Hazardous or Safe?".
 * Both buttons use the same neutral color so the layout gives nothing away.
 */
public class JudgeModal extends Modal {
    private final String title;
    private final String look;
    private final String sprite;
    private final Rect rect;

    public JudgeModal(String title, String look, String sprite, Consumer<Boolean> onJudge, Runnable onCancel) {
        this.title = title;
        this.look = look;
        this.sprite = sprite;
        this.rect = Rect.centered(Config.WIDTH / 2, Config.HEIGHT / 2, 760, 400);
        int y = rect.bottom() - 82;
        buttons.add(new Button(new Rect(rect.centerX() - 250, y, 230, 54), "Hazardous", () -> {
            close();
            onJudge.accept(true);
        }, Config.STORM, KeyCode.H));
        buttons.add(new Button(new Rect(rect.centerX() + 20, y, 230, 54), "Safe", () -> {
            close();
            onJudge.accept(false);
        }, Config.STORM, KeyCode.S));
        buttons.add(Button.outline(new Rect(rect.right() - 130, rect.top() + 14, 110, 36), "Back", () -> {
            close();
            onCancel.run();
        }, Config.MUTED, KeyCode.ESCAPE));
    }

    @Override
    public void draw(GraphicsContext g) {
        dim(g);
        Draw.card(g, rect, Config.PAPER, 24);
        Draw.text(g, "Inspect: " + title, rect.left() + 36, rect.top() + 24, 26, Config.INK, true);
        Rect pic = new Rect(rect.left() + 36, rect.top() + 80, 150, 150);
        Draw.fillRect(g, Config.CARD, pic, 16);
        Draw.strokeRect(g, Config.LINE, pic, 2, 16);
        Art.blit(g, sprite, pic.centerX(), pic.bottom() - 14, 120, "midbottom");
        Draw.paragraph(g, look, new Rect(pic.right() + 28, pic.top() + 4, rect.right() - pic.right() - 64, 160), 19,
                Config.INK);
        Draw.text(g, "Is this hazardous, or safe as it is?   (H / S keys)", rect.centerX(), rect.bottom() - 116, 16,
                Config.MUTED, true, "midtop");
        for (Button b : buttons) {
            b.draw(g);
        }
    }
}
