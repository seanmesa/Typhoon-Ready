package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.List;

import typhoonready.Config;

/** A simple message with a list of lines and one button. */
public class InfoModal extends Modal {
    private final String title;
    private final List<String> lines;
    private final Color color;
    private final Rect rect;

    public InfoModal(String title, List<String> lines, Runnable onClose, String button, Color color, int width,
                     int maxHeight) {
        this.title = title;
        this.lines = lines;
        this.color = color;
        int needed = 86 + 100;
        for (String line : lines) {
            needed += Draw.paragraphHeight(line, width - 80, 17) + 8;
        }
        this.rect = Rect.centered(Config.WIDTH / 2, Config.HEIGHT / 2, width, Math.max(240, Math.min(maxHeight, needed)));
        buttons.add(new Button(new Rect(rect.centerX() - 110, rect.bottom() - 74, 220, 52), button, () -> {
            close();
            onClose.run();
        }, color, KeyCode.ENTER));
    }

    @Override
    public void draw(GraphicsContext g) {
        dim(g);
        Draw.card(g, rect, Config.PAPER, 24);
        Draw.fillCorners(g, color, new Rect(rect.left(), rect.top(), rect.w, 64), 24, 24, 0, 0);
        Draw.text(g, title, rect.centerX(), rect.top() + 32, 26, Config.WHITE, true, "center");
        int y = rect.top() + 86;
        for (String line : lines) {
            y = Draw.paragraph(g, line, new Rect(rect.left() + 40, y, rect.w - 80, 300), 17, Config.INK) + 8;
        }
        for (Button b : buttons) {
            b.draw(g);
        }
    }
}
