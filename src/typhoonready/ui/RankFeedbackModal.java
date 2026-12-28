package typhoonready.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import java.util.List;

import typhoonready.Config;
import typhoonready.GameState.RankOutcome;
import typhoonready.GameState.StatDelta;
import typhoonready.models.Event;

/** Shown after a ranking question: the player's order next to the best order, with a match percentage. */
public class RankFeedbackModal extends Modal {
    private final Event event;
    private final RankOutcome outcome;
    private final Rect rect;
    private final Button space;
    private double anim = 0.0;

    public RankFeedbackModal(Event event, RankOutcome outcome, Runnable onClose) {
        this.event = event;
        this.outcome = outcome;
        this.rect = Rect.centered(Config.WIDTH / 2, Config.HEIGHT / 2, 1000, 640);
        Runnable done = () -> {
            close();
            onClose.run();
        };
        buttons.add(new Button(new Rect(rect.centerX() - 110, rect.bottom() - 70, 220, 52), "OK", done, Config.INFO,
                KeyCode.ENTER));
        space = new Button(new Rect(0, 0, 0, 0), "", done, Config.INFO, KeyCode.SPACE);
    }

    @Override
    public void handleEvent(InputEvent e) {
        if (anim < 0.25) {
            return;   // avoid accidental double clicks
        }
        if (!space.handleEvent(e)) {
            super.handleEvent(e);
        }
    }

    @Override
    public void update(double dt) {
        anim = Math.min(1.0, anim + dt * 3);
    }

    @Override
    public void draw(GraphicsContext g) {
        dim(g);
        Color color = Config.QUALITY_COLORS.get(outcome.quality());
        Draw.card(g, rect, Config.PAPER, 24);
        Draw.fillCorners(g, color, new Rect(rect.left(), rect.top(), rect.w, 64), 24, 24, 0, 0);
        String label = outcome.quality().equals("good") ? "Great prioritizing!"
                : outcome.quality().equals("ok") ? "Close, but some are out of place" : "The priorities are mixed up";
        Draw.text(g, label, rect.left() + 30, rect.top() + 32, 25, Config.WHITE, true, "midleft");
        Draw.text(g, outcome.percent() + "% match", rect.right() - 30, rect.top() + 32, 25, Config.WHITE, true,
                "midright");

        List<Event.RankItem> items = event.getRankItems();
        int colW = (rect.w - 90) / 2;
        int leftX = rect.left() + 30;
        int rightX = leftX + colW + 30;
        int y = rect.top() + 82;
        Draw.text(g, "Your order", leftX, y, 17, Config.MUTED, true);
        Draw.text(g, "Best order", rightX, y, 17, Config.MUTED, true);
        y += 28;
        for (int pos = 0; pos < items.size(); pos++) {
            int mine = outcome.order().get(pos);
            boolean exact = mine == pos;
            int off = Math.abs(mine - pos);
            Color mark = exact ? Config.SAFE : off == 1 ? Config.WARN : Config.DANGER;
            Rect a = new Rect(leftX, y, colW, 44);
            Draw.fillRect(g, Config.CARD, a, 10);
            Draw.strokeRect(g, mark, a, 2, 10);
            Draw.text(g, (pos + 1) + ".", a.left() + 12, a.centerY(), 16, mark, true, "midleft");
            int ha = Draw.paragraphHeight(items.get(mine).text(), a.w - 50, 14);
            Draw.paragraph(g, items.get(mine).text(), new Rect(a.left() + 38, a.centerY() - ha / 2, a.w - 50, 40), 14,
                    Config.INK);
            Rect b = new Rect(rightX, y, colW, 44);
            Draw.fillRect(g, Config.CARD, b, 10);
            Draw.strokeRect(g, Config.LINE, b, 2, 10);
            Draw.text(g, (pos + 1) + ".", b.left() + 12, b.centerY(), 16, Config.PURPLE, true, "midleft");
            int hb = Draw.paragraphHeight(items.get(pos).text(), b.w - 50, 14);
            Draw.paragraph(g, items.get(pos).text(), new Rect(b.left() + 38, b.centerY() - hb / 2, b.w - 50, 40), 14,
                    Config.INK);
            y += 50;
        }
        Draw.text(g, "Green = exact spot  ·  Orange = one place off  ·  Red = further off", leftX, y + 2, 13,
                Config.MUTED);
        y += 26;
        y = Draw.paragraph(g, event.getRankFeedback(), new Rect(leftX, y, rect.w - 60, 80), 17, Config.INK) + 6;
        if (!event.getRankTip().isEmpty()) {
            y = Draw.paragraph(g, "Tip: " + event.getRankTip(), new Rect(leftX, y, rect.w - 60, 60), 15, Config.INFO);
        }
        int x = leftX;
        for (StatDelta d : outcome.deltas()) {
            Color col = d.amount() > 0 ? Config.SAFE : Config.DANGER;
            Rect t = Draw.text(g, (d.amount() > 0 ? "+" : "") + d.amount() + " " + d.label(), x, rect.bottom() - 102, 17,
                    col, true);
            x = t.right() + 24;
        }
        for (Button b : buttons) {
            b.draw(g);
        }
    }
}
