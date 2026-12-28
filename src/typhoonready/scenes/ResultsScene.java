package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import typhoonready.ui.Colors;
import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.models.ScoreCard;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** Results report card. */
public class ResultsScene extends Scene {
    private static final Color[] BAR_COLORS = {Config.SAFE, Config.INFO, Config.WARN, Config.DANGER};
    private static final Map<String, Color> GRADE_COLORS = Map.of(
            "S", Config.SUN, "A", Config.SUN, "B", Colors.rgb(190, 220, 255), "C", Colors.rgb(255, 214, 170),
            "D", Colors.rgb(255, 190, 190));

    private final ScoreCard card;
    private double angle = 0.0;

    public ResultsScene(Game game) {
        super(game);
        card = state().getScore().compute(state());
        int cx = Config.WIDTH / 2;
        buttons.add(new Button(new Rect(cx - 330, 640, 200, 54), "Play again", () -> game.goTo("setup"), Config.SAFE,
                KeyCode.ENTER));
        buttons.add(Button.outline(new Rect(cx - 100, 640, 200, 54), "Lessons", () -> game.goTo("lessons"), Config.INFO,
                null));
        buttons.add(new Button(new Rect(cx + 130, 640, 200, 54), "Menu", () -> game.goTo("title"), Config.STORM));
    }

    @Override
    protected boolean allowMenu() {
        return false;
    }

    public ScoreCard getCard() {
        return card;
    }

    @Override
    protected void onEvent(InputEvent event) {
        if (event.isKey(KeyCode.ESCAPE)) {
            game.goTo("title");
        }
    }

    @Override
    protected void tick(double dt) {
        angle += dt;
    }

    @Override
    protected void render(GraphicsContext g) {
        GameState s = state();
        ScoreCard sc = card;
        Draw.fillRect(g, sc.survived() ? Config.SKY : Colors.rgb(120, 132, 160), new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        if (sc.survived()) {
            Draw.fillCircle(g, Config.SUN, 86, 96, 50);
        }
        Art.typhoonSymbol(g, Config.WIDTH - 110, 110, 50, angle, Colors.rgb(230, 240, 252));
        Rect panel = new Rect(170, 24, Config.WIDTH - 340, 600);
        Draw.card(g, panel, Config.PAPER, 28);
        String headline = sc.survived() ? "Your family made it through!" : "The game ended early";
        Draw.text(g, headline, panel.centerX(), panel.top() + 22, 24, Config.MUTED, true, "midtop");
        Draw.fillCircle(g, GRADE_COLORS.get(sc.grade()), panel.left() + 150, panel.top() + 150, 70);
        Draw.text(g, sc.grade(), panel.left() + 150, panel.top() + 150, 84, Config.INK, true, "center");
        Draw.text(g, "\"" + sc.title() + "\"", panel.left() + 260, panel.top() + 80, 30, Config.STORM, true);
        Draw.text(g, "Total score: " + sc.total() + " / 100", panel.left() + 260, panel.top() + 124, 22, Config.INK, true);
        Draw.text(g, s.getTyphoon().displayName() + "  ·  TCWS #" + s.getSignal().level() + "  ·  " + s.getLocation().name(),
                panel.left() + 260, panel.top() + 158, 16, Config.MUTED);
        int good = s.getScore().count("good");
        int eval = s.getScore().evaluationPercent();
        Rect et = Draw.text(g, "Good responses: " + good + " / " + s.getScore().getDecisions().size() + "   ·   Evaluation: ",
                panel.left() + 260, panel.top() + 184, 16, Config.MUTED);
        Draw.text(g, eval + "% (" + typhoonready.models.ScoreKeeper.verdict(eval)[0] + ")", et.right(), panel.top() + 184,
                16, EvaluationScene.verdictColor(eval), true);

        int y = panel.top() + 250;
        int i = 0;
        for (Map.Entry<String, Integer> row : sc.asRows().entrySet()) {
            Draw.text(g, row.getKey(), panel.left() + 60, y, 18, Config.INK, true);
            Draw.progressBar(g, new Rect(panel.left() + 260, y + 2, 520, 20), row.getValue(), 100, BAR_COLORS[i],
                    Config.LINE);
            Draw.text(g, String.valueOf(row.getValue()), panel.left() + 800, y, 18, Config.INK, true);
            y += 38;
            i++;
        }
        List<String> weights = new ArrayList<>();
        for (Map.Entry<String, Double> w : Config.SCORE_WEIGHTS.entrySet()) {
            String k = w.getKey();
            weights.add(Character.toUpperCase(k.charAt(0)) + k.substring(1) + " " + (int) (w.getValue() * 100) + "%");
        }
        Draw.text(g, "Weights: " + String.join("  ·  ", weights), panel.left() + 60, y, 13, Config.MUTED);
        y += 30;
        Draw.text(g, "What to improve:", panel.left() + 60, y, 17, Config.INK, true);
        y += 26;
        List<String> tips = new ArrayList<>(sc.notes());
        for (GameState.LogEntry e : s.getLog()) {
            if (e.quality().equals("bad")) {
                tips.add(e.title() + ": " + e.feedback());
            }
        }
        if (tips.isEmpty()) {
            tips.add("Nothing! Your preparation and decisions were excellent.");
        }
        for (String tip : tips.subList(0, Math.min(3, tips.size()))) {
            if (y > panel.bottom() - 40) {
                break;
            }
            String text = tip.length() < 150 ? tip : tip.substring(0, 147) + "…";
            y = Draw.paragraph(g, "• " + text, new Rect(panel.left() + 60, y, panel.w - 120, 60), 15) + 4;
        }
    }
}
