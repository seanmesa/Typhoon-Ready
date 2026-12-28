package typhoonready.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import typhoonready.Config;

/** A yes / no question. */
public class ConfirmModal extends Modal {
    private final String title;
    private final String message;
    private final Rect rect;

    public ConfirmModal(String title, String message, Runnable onYes, String yes, String no, Runnable onNo) {
        this.title = title;
        this.message = message;
        this.rect = Rect.centered(Config.WIDTH / 2, Config.HEIGHT / 2, 620, 300);
        int y = rect.bottom() - 80;
        buttons.add(new Button(new Rect(rect.centerX() - 230, y, 210, 52), yes, () -> {
            close();
            onYes.run();
        }, Config.SAFE, KeyCode.ENTER));
        buttons.add(Button.outline(new Rect(rect.centerX() + 20, y, 210, 52), no, () -> {
            close();
            if (onNo != null) {
                onNo.run();
            }
        }, Config.INFO, KeyCode.ESCAPE));
    }

    public ConfirmModal(String title, String message, Runnable onYes, String yes, String no) {
        this(title, message, onYes, yes, no, null);
    }

    @Override
    public void draw(GraphicsContext g) {
        dim(g);
        Draw.card(g, rect, Config.PAPER, 24);
        Draw.text(g, title, rect.centerX(), rect.top() + 30, 28, Config.INK, true, "midtop");
        Draw.paragraph(g, message, new Rect(rect.left() + 40, rect.top() + 84, rect.w - 80, 120), 18, Config.INK,
                false, "center");
        for (Button b : buttons) {
            b.draw(g);
        }
    }
}
