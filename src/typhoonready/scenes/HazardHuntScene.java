package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.data.Content;
import typhoonready.models.Location;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.Diorama;
import typhoonready.ui.Draw;
import typhoonready.ui.Hud;
import typhoonready.ui.InfoModal;
import typhoonready.ui.InputEvent;
import typhoonready.ui.JudgeModal;
import typhoonready.ui.Rect;

/**
 * Stage 3, AFTER (part 1): a timed hazard check. Real hazards and harmless look-alikes are mixed
 * around the house. The player inspects each one and decides whether it is hazardous or safe.
 */
public class HazardHuntScene extends Scene {
    public static final Rect HUNT_RECT = new Rect(0, 64, Config.WIDTH, Config.HEIGHT - 64);

    /** Sprite, position (diorama-local, midbottom), width, and click radius of a spot. */
    private record Layout(String sprite, int x, int y, int width, int radius) {
    }

    private static Layout at(String sprite, int x, int y, int width, int radius) {
        return new Layout(sprite, x, y, width, radius);
    }

    /** What can be inspected in each location, and where. Hazards and look-alikes are deliberately mixed. */
    private static final Map<String, Map<String, Layout>> LAYOUTS = new LinkedHashMap<>();

    static {
        Map<String, Layout> coastal = new LinkedHashMap<>();
        coastal.put("s-cable", at("s-cable", 95, 600, 120, 55));
        coastal.put("flood", at("h-flood", 290, 652, 160, 60));
        coastal.put("s-planter", at("s-planter", 410, 652, 80, 38));
        coastal.put("drum", at("h-drum", 480, 596, 56, 30));
        coastal.put("debris", at("h-debris", 585, 656, 110, 48));
        coastal.put("s-puddle", at("s-puddle", 690, 656, 110, 45));
        coastal.put("s-sheets", at("s-sheets", 810, 652, 96, 42));
        coastal.put("tire", at("h-tire", 905, 654, 84, 38));
        coastal.put("s-drum", at("s-drum", 965, 600, 60, 32));
        coastal.put("wire", at("h-wire", 1070, 600, 150, 62));
        coastal.put("tree", at("tree", 1210, 610, 130, 65));
        LAYOUTS.put("coastal", coastal);

        Map<String, Layout> riverside = new LinkedHashMap<>();
        riverside.put("s-cable", at("s-cable", 95, 600, 120, 55));
        riverside.put("flood", at("h-flood", 290, 652, 160, 60));
        riverside.put("s-planter", at("s-planter", 410, 652, 80, 38));
        riverside.put("drum", at("h-drum", 480, 596, 56, 30));
        riverside.put("debris", at("h-debris", 585, 656, 110, 48));
        riverside.put("s-puddle", at("s-puddle", 690, 656, 110, 45));
        riverside.put("crack", at("h-crack", 650, 520, 64, 34));
        riverside.put("s-wall", at("s-wall", 830, 520, 64, 34));
        riverside.put("s-sheets", at("s-sheets", 810, 652, 96, 42));
        riverside.put("tire", at("h-tire", 905, 654, 84, 38));
        riverside.put("s-drum", at("s-drum", 965, 600, 60, 32));
        riverside.put("wire", at("h-wire", 1070, 600, 150, 62));
        riverside.put("s-tree", at("s-tree", 1210, 610, 90, 45));
        LAYOUTS.put("riverside", riverside);

        Map<String, Layout> hillside = new LinkedHashMap<>();
        hillside.put("s-cable", at("s-cable", 95, 600, 120, 55));
        hillside.put("slide", at("h-slide", 300, 640, 170, 70));
        hillside.put("s-planter", at("s-planter", 420, 656, 76, 36));
        hillside.put("drum", at("h-drum", 480, 596, 56, 30));
        hillside.put("debris", at("h-debris", 585, 656, 110, 48));
        hillside.put("crack", at("h-crack", 712, 556, 50, 28));
        hillside.put("s-wall", at("s-wall", 800, 556, 50, 28));
        hillside.put("s-sheets", at("s-sheets", 760, 652, 96, 42));
        hillside.put("tire", at("h-tire", 880, 654, 84, 38));
        hillside.put("s-drum", at("s-drum", 965, 600, 60, 32));
        hillside.put("wire", at("h-wire", 1070, 600, 150, 62));
        hillside.put("s-gabion", at("s-gabion", 1205, 650, 120, 50));
        LAYOUTS.put("hillside", hillside);
    }

    private final Map<String, Layout> layout;
    private final List<String> spots;                               // every inspectable id
    private final Map<String, Boolean> judged = new LinkedHashMap<>();   // id -> player said hazardous?
    private boolean revealed = false;
    private double timeLeft = Config.HAZARD_HUNT_SECONDS;
    private boolean started = false;
    private final Diorama diorama;
    private double pulse = 0.0;
    private String hover = null;

    public HazardHuntScene(Game game) {
        super(game);
        Location loc = state().getLocation();
        layout = LAYOUTS.getOrDefault(loc.id(), LAYOUTS.get("coastal"));
        spots = new ArrayList<>(layout.keySet());
        diorama = new Diorama(HUNT_RECT, loc.id(), "after", 0.0, 11L);
        diorama.setWaterLevel(0.0);
        diorama.setExtraDraw(this::drawSpots);
        buttons.add(new Button(new Rect(Config.WIDTH - 170, 9, 150, 46), "Done", this::end, Config.SAFE));
    }

    @Override
    public void onEnter() {
        openModal(new InfoModal("Hazard check", List.of(
                "The typhoon has passed. Look around the house: " + spots.size() + " things here need a closer look.",
                "Click each one, read what you see, and decide: HAZARDOUS or SAFE? Some look dangerous but are fine, and "
                        + "some look harmless but aren't.",
                "You have " + Config.HAZARD_HUNT_SECONDS + " seconds. Hazards you never check count as missed."),
                this::start, "Start", Config.SAFE, 760, 380));
    }

    private void start() {
        started = true;
    }

    // -- getters (used by the smoke test) ------------------------------------------------
    /** Every inspectable id (real hazards and look-alikes). */
    public List<String> getSpots() {
        return spots;
    }

    /** Only the real hazards. */
    public List<String> getHazards() {
        List<String> result = new ArrayList<>();
        for (String id : spots) {
            if (Content.SPOTS.get(id).hazardous()) {
                result.add(id);
            }
        }
        return result;
    }

    public boolean isRevealed() {
        return revealed;
    }

    // -- spots ------------------------------------------------------------------------
    /** Center of a spot's sprite in diorama-local coordinates. */
    public int[] hazardCenter(String id) {
        Layout l = layout.get(id);
        int height = Art.heightFor(l.sprite(), l.width());
        return new int[]{l.x(), l.y() - height / 2};
    }

    private String spotAt(int screenX, int screenY) {
        int lx = screenX - HUNT_RECT.left();
        int ly = screenY - HUNT_RECT.top();
        String best = null;
        double bestD = Double.MAX_VALUE;
        for (String id : spots) {
            int[] c = hazardCenter(id);
            double d = Math.hypot(lx - c[0], ly - c[1]);
            if (d <= layout.get(id).radius() && d < bestD) {
                best = id;
                bestD = d;
            }
        }
        return best;
    }

    private void drawSpots(GraphicsContext surf) {
        for (String id : spots) {
            Layout l = layout.get(id);
            Art.blit(surf, l.sprite(), l.x(), l.y(), l.width(), "midbottom");
        }
        for (String id : spots) {
            int[] c = hazardCenter(id);
            int radius = layout.get(id).radius() + 4;
            Content.Spot spot = Content.SPOTS.get(id);
            Boolean said = judged.get(id);
            if (said == null && !revealed) {
                if (id.equals(hover) && started) {
                    Draw.strokeCircle(surf, Draw.withAlpha(Config.WHITE, 220), c[0], c[1], radius, 3);
                }
                continue;
            }
            if (said == null && !spot.hazardous()) {
                continue;   // an unchecked look-alike: nothing to point out
            }
            boolean correct = said != null && said == spot.hazardous();
            Color color = said == null ? Config.WARN : correct ? Config.SAFE : Config.DANGER;
            for (int k = 0; k < 16; k++) {
                double a0 = k * 2 * Math.PI / 16 + pulse;
                Draw.arc(surf, color, c[0] - radius, c[1] - radius, radius * 2, radius * 2, a0, a0 + 0.25, 4);
            }
            String tag = (spot.hazardous() ? "Hazard" : "Safe") + (said == null ? " (missed)" : correct ? " ✓" : " ✗");
            Rect img = Draw.measure(tag, c[0], c[1] - radius - 6, 14, true, "midbottom");
            Draw.fillRect(surf, color, img.inflate(12, 6), 8);
            Draw.text(surf, tag, c[0], c[1] - radius - 6, 14, Config.WHITE, true, "midbottom");
        }
    }

    @Override
    protected void onEvent(InputEvent event) {
        if (event.type == InputEvent.Type.MOUSE_MOTION) {
            hover = spotAt(event.x, event.y);
            return;
        }
        if (!event.isClick(InputEvent.LEFT) || !started || revealed) {
            return;
        }
        String id = spotAt(event.x, event.y);
        if (id == null) {
            toast("Nothing unusual there. Look closer at the objects.", Config.INFO);
            return;
        }
        if (judged.containsKey(id)) {
            toast("You already checked that one.", Config.INFO);
            return;
        }
        Content.Spot spot = Content.SPOTS.get(id);
        started = false;
        openModal(new JudgeModal(spot.label(), spot.look(), layout.get(id).sprite(), said -> judge(id, said),
                this::resume));
    }

    /** Record the player's call on one spot and explain the answer. */
    public void judge(String id, boolean saidHazardous) {
        if (judged.containsKey(id) || revealed) {
            return;
        }
        judged.put(id, saidHazardous);
        Content.Spot spot = Content.SPOTS.get(id);
        boolean correct = saidHazardous == spot.hazardous();
        String verdict = spot.hazardous() ? "This IS a hazard." : "This one is actually safe.";
        Color color = correct ? Config.SAFE : spot.hazardous() ? Config.DANGER : Config.WARN;
        String title = correct ? "Tama! Correct" : spot.hazardous() ? "Delikado! You missed a hazard" : "Over-cautious";
        started = false;
        openModal(new InfoModal(title, List.of(verdict, spot.info()), this::resume, "OK", color, 700, 380));
    }

    private void resume() {
        if (judged.size() == spots.size()) {
            end();
        } else {
            started = true;
        }
    }

    public void end() {
        if (revealed) {
            return;
        }
        revealed = true;
        started = false;
        int correct = 0;
        int missed = 0;
        int wrongHazard = 0;
        int overCautious = 0;
        for (String id : spots) {
            Content.Spot spot = Content.SPOTS.get(id);
            Boolean said = judged.get(id);
            if (said == null && !spot.hazardous()) {
                continue;   // unchecked look-alikes aren't scored
            }
            String q = state().recordSpot(spot, said);
            if (q.equals("good")) {
                correct++;
            } else if (said == null) {
                missed++;
            } else if (spot.hazardous()) {
                wrongHazard++;
            } else {
                overCautious++;
            }
        }
        List<String> lines = new ArrayList<>();
        lines.add("You checked " + judged.size() + " of " + spots.size() + " things and judged " + correct
                + " correctly.");
        if (wrongHazard > 0) {
            lines.add("• " + wrongHazard + " real hazard(s) were called safe. These are the ones that hurt people after a typhoon.");
        }
        if (missed > 0) {
            lines.add("• " + missed + " hazard(s) were never checked.");
        }
        if (overCautious > 0) {
            lines.add("• " + overCautious + " safe thing(s) were called hazardous. Being careful is good, but learn the difference.");
        }
        if (wrongHazard + missed + overCautious == 0) {
            lines.add("Galing! You told every hazard apart from the harmless look-alikes.");
        }
        lines.add("The marks on the scene show the real answer for each one.");
        buttons = new ArrayList<>();
        openModal(new InfoModal("Hazard check results", lines, () -> game.goTo("after_events"), "Continue",
                Config.SAFE, 860, 520));
    }

    @Override
    protected void tick(double dt) {
        diorama.update(dt);
        pulse += dt;
        if (started && modal == null) {
            timeLeft -= dt;
            if (timeLeft <= 0) {
                timeLeft = 0;
                end();
            }
        }
    }

    @Override
    protected void render(GraphicsContext g) {
        diorama.draw(g);
        Hud.topBar(g, state(), "after", "Hazard check");
        Draw.text(g, "Checked: " + judged.size() + " / " + spots.size(), 560, 20, 22, Config.SUN, true);
        Color tCol = timeLeft < 15 ? Config.DANGER : Config.WHITE;
        Draw.text(g, "Time: " + (int) Math.ceil(timeLeft) + "s", 800, 20, 22, tCol, true);
    }
}
