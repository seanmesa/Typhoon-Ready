package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.List;

import typhoonready.Config;
import typhoonready.GameState.StatDelta;

/** Shown after every decision: correct or wrong, the explanation, a tip, and stat changes. */
public class FeedbackModal extends Modal {
    private final String quality;
    private final String feedback;
    private final String tip;
    private final List<StatDelta> deltas;
    private final String title;
    private double anim = 0.0;
    private final Rect rect;
    private final Button space;

    public FeedbackModal(String quality, String feedback, String tip, List<StatDelta> deltas, Runnable onClose) {
        this.quality = quality;
        this.feedback = feedback;
        this.tip = tip;
        this.deltas = deltas;
        this.title = Config.QUALITY_LABELS.get(quality);
        int height = 122 + Draw.paragraphHeight(feedback, 680, 19) + 150;
        if (!tip.isEmpty()) {
            height += Draw.paragraphHeight(tip, 640, 17) + 62;
        }
        this.rect = Rect.centered(Config.WIDTH / 2, Config.HEIGHT / 2 + 30, 780, Math.max(360, Math.min(560, height)));
        Runnable done = () -> {
            close();
            onClose.run();
        };
        buttons.add(new Button(new Rect(rect.centerX() - 110, rect.bottom() - 74, 220, 52), "OK", done,
                Config.INFO, KeyCode.ENTER));
        space = new Button(new Rect(0, 0, 0, 0), "", done, Config.INFO, KeyCode.SPACE);
    }

    @Override
    public void handleEvent(InputEvent event) {
        if (anim < 0.25) {
            return;  // avoid accidental double clicks
        }
        if (!space.handleEvent(event)) {
            super.handleEvent(event);
        }
    }

    @Override
    public void update(double dt) {
        anim = Math.min(1.0, anim + dt * 3);
    }

    @Override
    public void draw(GraphicsContext g) {
        dim(g);
        int offset = (int) (Math.pow(1 - anim, 2) * 60);
        Rect r = rect.move(0, offset);
        Color color = Config.QUALITY_COLORS.get(quality);
        Draw.card(g, r, Config.PAPER, 28);
        // badge
        int cx = r.centerX();
        int cy = r.top();
        Draw.fillCircle(g, Config.PAPER, cx, cy, 58);
        Draw.fillCircle(g, color, cx, cy, 50);
        if (quality.equals("good")) {
            Draw.lines(g, Config.WHITE, new double[][]{{cx - 22, cy}, {cx - 6, cy + 16}, {cx + 24, cy - 16}}, 9);
        } else if (quality.equals("ok")) {
            Draw.line(g, Config.WHITE, cx - 20, cy, cx + 20, cy, 9);
        } else {
            Draw.line(g, Config.WHITE, cx - 16, cy - 16, cx + 16, cy + 16, 9);
            Draw.line(g, Config.WHITE, cx + 16, cy - 16, cx - 16, cy + 16, 9);
        }
        Draw.text(g, title, cx, r.top() + 62, 42, color, true, "midtop");
        int y = Draw.paragraph(g, feedback, new Rect(r.left() + 50, r.top() + 122, r.w - 100, 140), 19, Config.INK,
                false, "center");
        if (!tip.isEmpty()) {
            int tipW = r.w - 100;
            Rect tipRect = new Rect(r.left() + 50, y + 12, tipW, Draw.paragraphHeight(tip, tipW - 40, 17) + 50);
            Draw.card(g, tipRect, Config.CARD, 16, Config.LINE, 2, false);
            Draw.text(g, "Alam mo ba? Did you know?", tipRect.left() + 20, tipRect.top() + 12, 17, Config.INFO, true);
            Draw.paragraph(g, tip, new Rect(tipRect.left() + 20, tipRect.top() + 38, tipRect.w - 40, 100), 17,
                    Config.INK);
        }
        // deltas
        int x = r.left() + 50;
        for (StatDelta d : deltas.subList(0, Math.min(6, deltas.size()))) {
            Color col = d.amount() > 0 ? Config.SAFE : Config.DANGER;
            Rect t = Draw.text(g, (d.amount() > 0 ? "+" : "") + d.amount() + " " + d.label(), x, r.bottom() - 112, 18,
                    col, true);
            x = t.right() + 24;
        }
        for (Button b : buttons) {
            b.setRect(b.getRect().withY(r.bottom() - 74));
            b.draw(g);
        }
    }
}
