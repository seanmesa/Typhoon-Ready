package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.models.Choice;
import typhoonready.models.Event;
import typhoonready.ui.Draw;
import typhoonready.ui.InfoModal;
import typhoonready.ui.Modal;
import typhoonready.ui.Rect;

/** Stage 2, DURING: the storm builds while the player responds to emergencies. */
public class DuringScene extends EventStageScene {

    public DuringScene(Game game) {
        super(game);
    }

    @Override
    public String stage() {
        return "during";
    }

    @Override
    protected String mood() {
        return "storm";
    }

    /** Room for story-triggered events (trapped, evacuation center). */
    @Override
    protected int maxEvents() {
        return Config.MAX_DURING_EVENTS + 2;
    }

    @Override
    protected Set<String> plan() {
        return state().getLibrary().planStage("during", state(), Config.MAX_DURING_EVENTS);
    }

    @Override
    protected double baseIntensity() {
        return state().getTyphoon().intensityAt(0.0);
    }

    @Override
    protected Modal intro() {
        GameState s = state();
        return new InfoModal(s.getTyphoon().displayName() + " has arrived!", List.of(
                "Signal No. " + s.getSignal().level() + ": " + s.getSignal().windLabel() + " (" + s.getSignal().windText() + ").",
                s.getSignal().impact() + ".",
                "The wind and rain will get stronger. Every decision affects the family's Safety, Health, Supplies and Morale.",
                "Remember: when you evacuate, you only have what's in the go-bag."),
                () -> { }, "I'm ready", Config.DANGER, 760, 380);
    }

    private double progress() {
        int total = Math.min(maxEvents(), count + remaining());
        return total > 0 ? (double) count / total : 1.0;
    }

    private String rainfall() {
        return state().getTyphoon().rainfallAt(progress());
    }

    @Override
    protected String headerExtra() {
        return state().getFlags().contains("evacuated") ? "At the evacuation center" : state().getLocation().name();
    }

    @Override
    protected void onNewEvent(Event e) {
        state().setStormProgress(progress());
        double intensity = state().getTyphoon().intensityAt(progress());
        if (e.getId().equals("d_eye")) {
            intensity = 0.1;
        }
        diorama.setIntensity(intensity);
        if (e.getId().equals("d_brownout")) {
            diorama.setDark(0.6);
        }
        diorama.setWaterLevel(state().getWaterLevel());
    }

    @Override
    protected void onChoice(Event e, Choice choice) {
        if (e.getId().equals("d_brownout") && choice.getRequires().contains("item:flashlight")) {
            diorama.setDark(0.3);
        }
    }

    @Override
    protected void finish() {
        openModal(new InfoModal("The typhoon has passed", List.of(
                "The wind has weakened and the rain has stopped. PAGASA says the typhoon is leaving your area.",
                "But the danger isn't over! Find the hazards around you before life goes back to normal."),
                () -> game.goTo("hazard"), "Find the hazards", Config.SAFE, 720, 340));
    }

    @Override
    protected void renderSceneExtras(GraphicsContext g) {
        String level = rainfall();
        Color color = Config.RAINFALL_COLORS.get(level);
        Rect box = new Rect(SCENE_RECT.left() + 12, SCENE_RECT.top() + 12, 210, 36);
        Draw.fillRect(g, color, box, 10);
        Draw.text(g, level.toUpperCase(Locale.ROOT) + " RAINFALL", box.centerX(), box.centerY(), 16,
                level.equals("yellow") ? Config.INK : Config.WHITE, true, "center");
        if (state().getFlags().contains("evacuated")) {
            Rect tag = new Rect(SCENE_RECT.left() + 232, SCENE_RECT.top() + 12, 250, 36);
            Draw.fillRect(g, Config.SAFE, tag, 10);
            Draw.text(g, "Evacuated (go-bag only)", tag.centerX(), tag.centerY(), 15, Config.WHITE, true, "center");
        }
    }
}
