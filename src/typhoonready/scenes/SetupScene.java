package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import typhoonready.ui.Colors;
import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.models.Household;
import typhoonready.models.Location;
import typhoonready.models.Member;
import typhoonready.models.Typhoon;
import typhoonready.models.WindSignal;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** Setup: choose a location, typhoon strength, and household. */
public class SetupScene extends Scene {
    /** Number keys 1-5 (top row or numpad) pick a wind signal. */
    private static final Map<KeyCode, Integer> SIGNAL_KEYS = Map.of(
            KeyCode.DIGIT1, 1, KeyCode.DIGIT2, 2, KeyCode.DIGIT3, 3, KeyCode.DIGIT4, 4, KeyCode.DIGIT5, 5,
            KeyCode.NUMPAD1, 1, KeyCode.NUMPAD2, 2, KeyCode.NUMPAD3, 3, KeyCode.NUMPAD4, 4, KeyCode.NUMPAD5, 5);

    private final Random rng = new Random();
    private String locationId = "coastal";
    private int signalLevel = 3;
    private Household household;
    private String typhoonName;
    private final Map<String, Rect> locRects = new LinkedHashMap<>();
    private final Map<Integer, Rect> sigRects = new LinkedHashMap<>();

    public SetupScene(Game game) {
        super(game);
        household = Household.generate(rng);
        typhoonName = pickName();
        int i = 0;
        for (String lid : Location.LOCATIONS.keySet()) {
            locRects.put(lid, new Rect(40 + i * 410, 96, 390, 250));
            i++;
        }
        for (int lvl : WindSignal.SIGNALS.keySet()) {
            sigRects.put(lvl, new Rect(40 + (lvl - 1) * 104, 412, 92, 76));
        }
        buttons.add(Button.outline(new Rect(40, 640, 200, 56), "Random", this::randomize, Config.INFO, null));
        buttons.add(Button.outline(new Rect(256, 640, 220, 56), "New family", this::rerollFamily, Config.INFO, null));
        buttons.add(new Button(new Rect(Config.WIDTH - 280, 636, 240, 62), "Start", this::start, Config.SAFE,
                Config.WHITE, 24, "solid", null, KeyCode.ENTER));
    }

    private String pickName() {
        return Typhoon.TYPHOON_NAMES.get(rng.nextInt(Typhoon.TYPHOON_NAMES.size()));
    }

    // -- getters and setters (used by the smoke test) -----------------------------------
    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public void setSignalLevel(int signalLevel) {
        this.signalLevel = signalLevel;
    }

    // -- actions ----------------------------------------------------------------------
    private void randomize() {
        List<String> ids = new ArrayList<>(Location.LOCATIONS.keySet());
        locationId = ids.get(rng.nextInt(ids.size()));
        signalLevel = 1 + rng.nextInt(5);
        typhoonName = pickName();
        rerollFamily();
    }

    private void rerollFamily() {
        household = Household.generate(rng);
    }

    public void start() {
        if (!Location.LOCATIONS.containsKey(locationId) || !WindSignal.SIGNALS.containsKey(signalLevel)) {
            toast("Choose a location and typhoon strength first.");
            return;
        }
        game.setState(new GameState(Location.LOCATIONS.get(locationId), WindSignal.SIGNALS.get(signalLevel), household,
                typhoonName, new Random(rng.nextLong())));
        game.goTo("before");
    }

    @Override
    protected void onEvent(InputEvent event) {
        if (event.isClick(InputEvent.LEFT)) {
            for (Map.Entry<String, Rect> e : locRects.entrySet()) {
                if (e.getValue().contains(event.x, event.y)) {
                    locationId = e.getKey();
                }
            }
            for (Map.Entry<Integer, Rect> e : sigRects.entrySet()) {
                if (e.getValue().contains(event.x, event.y)) {
                    signalLevel = e.getKey();
                }
            }
        } else if (event.type == InputEvent.Type.KEY_DOWN && SIGNAL_KEYS.containsKey(event.key)) {
            signalLevel = SIGNAL_KEYS.get(event.key);
        }
    }

    // -- drawing ----------------------------------------------------------------------
    @Override
    protected void render(GraphicsContext g) {
        Draw.fillRect(g, Config.PAPER, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        Draw.text(g, "Where do you live?", 40, 30, 34, Config.INK, true);
        Draw.text(g, "Click to choose  ·  1–5 for the signal  ·  Esc for menu", Config.WIDTH - 40, 46, 15,
                Config.MUTED, false, "midright");
        for (Map.Entry<String, Rect> e : locRects.entrySet()) {
            String lid = e.getKey();
            Rect rect = e.getValue();
            Location loc = Location.LOCATIONS.get(lid);
            boolean selected = lid.equals(locationId);
            Draw.card(g, rect, Config.CARD, 18, selected ? Config.INFO : Config.LINE, selected ? 5 : 3, true);
            Rect scene = new Rect(rect.left() + 14, rect.top() + 14, rect.w - 28, 150);
            Draw.fillRect(g, Config.SKY_LIGHT, scene, 10);
            if (lid.equals("coastal")) {
                Draw.fillCorners(g, Config.SEA, new Rect(scene.left(), scene.bottom() - 30, scene.w, 30), 0, 0, 10, 10);
            } else if (lid.equals("riverside")) {
                Draw.fillCorners(g, Config.FLOOD_BROWN, new Rect(scene.left(), scene.bottom() - 14, scene.w, 14),
                        0, 0, 10, 10);
            }
            if (lid.equals("hillside")) {
                Art.blit(g, "house-hillside", scene.left(), scene.top(), scene.w, scene.h, "topleft", 0, 255);
            } else {
                Art.blit(g, "house-" + lid, scene.centerX(), scene.bottom() - 4, 180, "midbottom");
            }
            Draw.text(g, loc.name(), rect.left() + 18, rect.top() + 174, 20, Config.INK, true);
            Draw.text(g, "Threat: " + loc.hazard(), rect.left() + 18, rect.top() + 204, 15, Config.DANGER, true);
            Draw.text(g, loc.description(), rect.left() + 18, rect.top() + 226, 13, Config.MUTED);
        }

        Draw.text(g, "Typhoon strength (PAGASA Wind Signal)", 40, 372, 22, Config.INK, true);
        for (Map.Entry<Integer, Rect> e : sigRects.entrySet()) {
            int lvl = e.getKey();
            WindSignal sig = WindSignal.SIGNALS.get(lvl);
            boolean selected = lvl == signalLevel;
            Rect r = selected ? e.getValue().inflate(10, 10) : e.getValue();
            Color c = sig.color();
            Color pale = Colors.mixWhite(c, 0.55);
            Draw.fillRect(g, selected ? c : pale, r, 14);
            if (selected) {
                Draw.strokeRect(g, Config.INK, r, 4, 14);
            }
            Draw.text(g, String.valueOf(lvl), r.centerX(), r.centerY(), 38, Config.WHITE, true, "center");
        }
        WindSignal sig = WindSignal.SIGNALS.get(signalLevel);
        Draw.text(g, "Bagyong " + typhoonName + " (fictional)  ·  " + sig.category() + " (" + sig.categoryAbbr() + ")",
                40, 504, 18, Config.INK, true);
        Draw.text(g, "TCWS #" + sig.level() + ": " + sig.windLabel() + ", " + sig.windText(), 40, 532, 16, Config.INK);
        Draw.text(g, "Lead time: " + sig.leadHours() + " hours  ·  Prep time in the game: " + sig.prepHours()
                + "h", 40, 556, 16, Config.INK);
        Draw.text(g, sig.impact(), 40, 580, 15, Config.MUTED);

        Rect fam = new Rect(600, 372, 640, 252);
        Draw.card(g, fam, Config.CARD, 18, Config.LINE);
        Draw.text(g, "Your family", fam.left() + 20, fam.top() + 14, 20, Config.INK, true);
        List<Member> members = household.getMembers();
        int slot = (fam.w - 40) / Math.max(4, members.size());
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            int x = fam.left() + 20 + i * slot;
            Art.blit(g, m.getRole(), x + slot / 2, fam.top() + 50, 72, "midtop");
            Draw.text(g, m.getName(), x + slot / 2, fam.top() + 162, 14, Config.INK, true, "midtop");
            if (!m.getNeeds().isEmpty()) {
                Draw.paragraph(g, "• " + m.getDescription(), new Rect(x + 4, fam.top() + 184, slot - 8, 60), 11,
                        Config.PURPLE, false, "center");
            }
        }
    }
}
