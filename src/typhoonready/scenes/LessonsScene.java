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
import typhoonready.GameState.LogEntry;
import typhoonready.ui.Button;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** Scrollable review of every decision and its explanation. */
public class LessonsScene extends Scene {
    private static final Map<String, String> STAGE_NAMES = Map.of(
            "before", "BEFORE", "during", "DURING", "after", "AFTER");

    private int scroll = 0;
    private final Rect view = new Rect(60, 110, Config.WIDTH - 120, 510);
    private final List<LogEntry> entries;
    private final List<Integer> heights = new ArrayList<>();

    public LessonsScene(Game game) {
        super(game);
        buttons.add(new Button(new Rect(Config.WIDTH / 2 - 100, 640, 200, 54), "Back", () -> game.goTo("results"),
                Config.INFO, KeyCode.ESCAPE));
        entries = state().getLog();
        for (LogEntry e : entries) {
            heights.add(entryHeight(e));
        }
    }

    @Override
    protected boolean allowMenu() {
        return false;
    }

    private int entryHeight(LogEntry e) {
        int w = view.w - 60;
        int h = 40 + Draw.paragraphHeight("You chose: " + e.choice(), w, 15) + Draw.paragraphHeight(e.feedback(), w, 15);
        if (!e.tip().isEmpty()) {
            h += Draw.paragraphHeight("Tip: " + e.tip(), w, 14);
        }
        return h + 20;
    }

    @Override
    protected void onEvent(InputEvent event) {
        int total = 0;
        for (int h : heights) {
            total += h + 10;
        }
        int maxScroll = Math.max(0, total - view.h);
        if (event.type == InputEvent.Type.MOUSE_WHEEL) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - event.wheelY * 40));
        } else if (event.isKey(KeyCode.DOWN) || event.isKey(KeyCode.UP)) {
            scroll = Math.max(0, Math.min(maxScroll, scroll + (event.key == KeyCode.DOWN ? 60 : -60)));
        }
    }

    @Override
    protected void render(GraphicsContext g) {
        Draw.fillRect(g, Config.PAPER, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        Draw.fillRect(g, Config.STORM, new Rect(0, 0, Config.WIDTH, 90));
        Draw.text(g, "Lessons from the game", 60, 22, 30, Config.WHITE, true);
        Draw.text(g, "Mouse wheel or Up/Down keys to scroll", Config.WIDTH - 60, 36, 15, Colors.rgb(210, 222, 240),
                false, "topright");
        Draw.clipped(g, view, () -> {
            int y = view.top() - scroll;
            for (int i = 0; i < entries.size(); i++) {
                int h = heights.get(i);
                if (y + h >= view.top() && y <= view.bottom()) {
                    drawEntry(g, entries.get(i), new Rect(view.left(), y, view.w, h));
                }
                y += h + 10;
            }
        });
    }

    private void drawEntry(GraphicsContext g, LogEntry e, Rect rect) {
        Color color = Config.QUALITY_COLORS.get(e.quality());
        Draw.card(g, rect, Config.CARD, 14, null, 3, false);
        Draw.fillCorners(g, color, new Rect(rect.left(), rect.top(), 10, rect.h), 14, 0, 0, 14);
        Draw.text(g, "[" + STAGE_NAMES.get(e.stage()) + "]  " + e.title(), rect.left() + 30, rect.top() + 10, 17,
                Config.INK, true);
        Draw.text(g, Config.QUALITY_LABELS.get(e.quality()), rect.right() - 20, rect.top() + 10, 17, color, true,
                "topright");
        int w = rect.w - 60;
        int y = Draw.paragraph(g, "You chose: " + e.choice(), new Rect(rect.left() + 30, rect.top() + 38, w, 100), 15,
                Config.MUTED);
        y = Draw.paragraph(g, e.feedback(), new Rect(rect.left() + 30, y, w, 100), 15, Config.INK);
        if (!e.tip().isEmpty()) {
            Draw.paragraph(g, "Tip: " + e.tip(), new Rect(rect.left() + 30, y, w, 100), 14, Config.INFO);
        }
    }
}
