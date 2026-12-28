package typhoonready.scenes;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.models.ScoreKeeper;
import typhoonready.models.ScoreKeeper.Group;
import typhoonready.ui.Button;
import typhoonready.ui.Colors;
import typhoonready.ui.Draw;
import typhoonready.ui.Rect;

/**
 * Evaluation shown when the game ends: what percentage of the player's responses were good, across
 * every question, ranking and hazard check, with a breakdown per part of the game.
 */
public class EvaluationScene extends Scene {
    private final int percent;
    private final String[] verdict;
    private final List<Group> groups;
    private final int good;
    private final int ok;
    private final int bad;
    private final List<String> review = new ArrayList<>();
    private double anim = 0.0;

    public EvaluationScene(Game game) {
        super(game);
        ScoreKeeper sk = state().getScore();
        percent = sk.evaluationPercent();
        verdict = ScoreKeeper.verdict(percent);
        groups = sk.groups();
        good = sk.count("good");
        ok = sk.count("ok");
        bad = sk.count("bad");
        for (GameState.LogEntry e : state().getLog()) {
            if (e.quality().equals("bad") && review.size() < 3) {
                review.add(e.title());
            }
        }
        int cx = Config.WIDTH / 2;
        buttons.add(new Button(new Rect(cx - 230, 646, 220, 54), "See report card", () -> game.goTo("results"),
                Config.SAFE, KeyCode.ENTER));
        buttons.add(Button.outline(new Rect(cx + 10, 646, 220, 54), "Review lessons", () -> game.goTo("lessons"),
                Config.INFO, null));
    }

    @Override
    protected boolean allowMenu() {
        return false;
    }

    public int getPercent() {
        return percent;
    }

    public static Color verdictColor(int p) {
        return p >= 85 ? Config.SAFE : p >= 70 ? Config.INFO : p >= 50 ? Config.WARN : Config.DANGER;
    }

    @Override
    protected void tick(double dt) {
        anim = Math.min(1.0, anim + dt * 1.2);
    }

    @Override
    protected void render(GraphicsContext g) {
        Draw.fillRect(g, Config.STORM, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        Rect panel = new Rect(60, 24, Config.WIDTH - 120, 606);
        Draw.card(g, panel, Config.PAPER, 28);
        Draw.text(g, "Your Evaluation", panel.left() + 40, panel.top() + 26, 30, Config.INK, true);
        Draw.text(g, "How good were your responses throughout the whole game?", panel.left() + 40, panel.top() + 68,
                17, Config.MUTED);

        // --- big gauge -------------------------------------------------------------
        Color color = verdictColor(percent);
        int gx = panel.left() + 200;
        int gy = panel.top() + 250;
        int r = 120;
        Draw.arc(g, Config.LINE, gx - r, gy - r, 2 * r, 2 * r, 0, 2 * Math.PI, 22);
        double shown = percent * easeOut(anim);
        double sweep = 2 * Math.PI * shown / 100.0;
        if (sweep > 0.01) {
            Draw.arc(g, color, gx - r, gy - r, 2 * r, 2 * r, Math.PI / 2 - sweep, Math.PI / 2, 22);
        }
        Draw.text(g, (int) Math.round(shown) + "%", gx, gy - 8, 64, Config.INK, true, "center");
        Draw.text(g, "good responses", gx, gy + 40, 16, Config.MUTED, true, "center");
        Rect pill = Rect.centered(gx, gy + r + 50, 220, 44);
        Draw.fillRect(g, color, pill, 22);
        Draw.text(g, verdict[0].toUpperCase(), pill.centerX(), pill.centerY(), 22, Config.WHITE, true, "center");
        Draw.paragraph(g, verdict[1], new Rect(gx - 150, pill.bottom() + 12, 300, 80), 15, Config.INK, false, "center");

        // --- breakdown -------------------------------------------------------------
        int x = panel.left() + 420;
        int w = panel.right() - x - 50;
        int y = panel.top() + 112;
        Draw.text(g, "Responses", x, y, 19, Config.INK, true);
        y += 32;
        int total = Math.max(1, good + ok + bad);
        Rect bar = new Rect(x, y, w, 26);
        Draw.fillRect(g, Config.LINE, bar, 13);
        int gw = (int) (w * (double) good / total);
        int ow = (int) (w * (double) ok / total);
        int bw = w - gw - ow;
        Draw.clipped(g, bar, () -> {
            Draw.fillRect(g, Config.SAFE, x, bar.top(), gw, bar.h, 0);
            Draw.fillRect(g, Config.WARN, x + gw, bar.top(), ow, bar.h, 0);
            if (bad > 0) {
                Draw.fillRect(g, Config.DANGER, x + gw + ow, bar.top(), bw, bar.h, 0);
            }
        });
        y += 36;
        Rect t = Draw.text(g, "● Good: " + good, x, y, 16, Config.SAFE, true);
        t = Draw.text(g, "● Half-right: " + ok, t.right() + 28, y, 16, Draw.darken(Config.WARN, 0.2), true);
        Draw.text(g, "● Risky: " + bad, t.right() + 28, y, 16, Config.DANGER, true);
        y += 44;

        Draw.text(g, "By part of the game", x, y, 19, Config.INK, true);
        y += 32;
        Group best = null;
        Group worst = null;
        for (Group grp : groups) {
            Draw.text(g, grp.label(), x, y, 16, Config.INK, true);
            Draw.progressBar(g, new Rect(x + 230, y + 2, w - 300, 18), grp.percent(), 100, verdictColor(grp.percent()),
                    Config.LINE);
            Draw.text(g, grp.percent() + "%", x + w, y, 16, Config.INK, true, "topright");
            y += 34;
            if (best == null || grp.percent() > best.percent()) {
                best = grp;
            }
            if (worst == null || grp.percent() < worst.percent()) {
                worst = grp;
            }
        }
        y += 6;
        if (best != null && worst != null && best != worst) {
            Draw.text(g, "Strongest: " + best.label() + "   ·   Needs work: " + worst.label(), x, y, 15,
                    Config.MUTED, true);
            y += 30;
        }
        Draw.text(g, review.isEmpty() ? "No risky responses. Galing!" : "Risky responses to review:", x, y, 17,
                Config.INK, true);
        y += 26;
        for (String item : review) {
            Draw.text(g, "• " + item, x + 6, y, 15, Config.DANGER);
            y += 22;
        }
        Draw.text(g, "Good = 100%, half-right = 50%, risky = 0%; ranking questions earn partial credit by how close your order was.",
                panel.left() + 40, panel.bottom() - 34, 13, Colors.rgb(130, 136, 146));
    }

    private static double easeOut(double t) {
        return 1 - Math.pow(1 - t, 3);
    }
}
