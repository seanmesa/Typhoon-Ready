package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import java.util.List;
import java.util.Map;

import typhoonready.Config;
import typhoonready.GameState;
import typhoonready.models.Member;

/** Top bar (HUD) and family panel shared by the game scenes. */
public final class Hud {
    private Hud() {
    }

    public static final List<String> STAGES = List.of("before", "during", "after");
    public static final Map<String, String> STAGE_LABELS = Map.of(
            "before", "BEFORE THE TYPHOON", "during", "DURING THE TYPHOON", "after", "AFTER THE TYPHOON");
    public static final int HUD_H = 64;

    private static final Color DIM_DOT = Colors.rgb(120, 140, 175);

    public static void stageDots(GraphicsContext g, int x, int y, String stage) {
        int current = STAGES.indexOf(stage);
        for (int i = 0; i < STAGES.size(); i++) {
            int cx = x + i * 70;
            if (i < 2) {
                Draw.fillRect(g, DIM_DOT, cx + 10, y - 2, 50, 4, 0);
            }
            Draw.fillCircle(g, i <= current ? Config.SUN : DIM_DOT, cx, y, 9);
            if (i < current) {
                Draw.lines(g, Config.STORM, new double[][]{{cx - 4, y}, {cx - 1, y + 3}, {cx + 4, y - 3}}, 2);
            }
        }
        Draw.text(g, "Before  ·  During  ·  After", x - 10, y + 12, 12, Colors.rgb(200, 214, 235));
    }

    public static void topBar(GraphicsContext g, GameState state, String stage, String extra) {
        Draw.fillRect(g, stage.equals("during") ? Config.NIGHT : Config.STORM, new Rect(0, 0, Config.WIDTH, HUD_H));
        Art.signalBadge(g, new Rect(12, 12, 92, 40), state.getSignal().level(), state.getSignal().color(), true);
        Draw.text(g, STAGE_LABELS.get(stage), 118, 12, 16, Config.WHITE, true);
        String line = state.getTyphoon().displayName() + (extra.isEmpty() ? "" : "  ·  " + extra);
        Draw.text(g, line, 118, 34, 14, Colors.rgb(210, 222, 240));
    }

    /** The four meters: Safety, Health, Supplies, Morale. */
    public static void stats(GraphicsContext g, GameState state, int x) {
        String[] labels = {"Safety", "Health", "Supplies", "Morale"};
        double[] values = {state.getStats().get("safety"), state.getHousehold().averageHealth(),
                state.getStats().get("supplies"), state.getStats().get("morale")};
        for (int i = 0; i < 4; i++) {
            int bx = x + i * 150;
            Draw.text(g, labels[i] + "  " + (int) values[i], bx, 10, 13, Config.WHITE, true);
            Draw.progressBar(g, new Rect(bx, 32, 130, 12), values[i], 100, Draw.statColor(values[i]));
        }
    }

    /** Portraits with a health bar for each family member. */
    public static Rect family(GraphicsContext g, GameState state, int x, int y) {
        List<Member> members = state.getHousehold().getMembers();
        int w = 74;
        Rect panel = new Rect(x, y, w * members.size() + 16, 112);
        Draw.fillRect(g, Colors.rgb(15, 27, 51, 190), panel, 14);
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            int mx = x + 8 + i * w;
            Art.blit(g, m.getRole(), mx + w / 2, y + 6, 44, "midtop", m.getHealth() > 0 ? 255 : 90);
            Draw.text(g, m.shortName(), mx + w / 2, y + 74, 12, Config.WHITE, true, "midtop");
            Draw.progressBar(g, new Rect(mx + 6, y + 94, w - 12, 8), m.getHealth(), 100, Draw.statColor(m.getHealth()));
        }
        return panel;
    }
}
