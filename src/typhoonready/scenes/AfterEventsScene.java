package typhoonready.scenes;

import java.util.List;
import java.util.Set;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.ui.InfoModal;
import typhoonready.ui.Modal;

/** Stage 3, AFTER (part 2): recovery decisions. */
public class AfterEventsScene extends EventStageScene {

    public AfterEventsScene(Game game) {
        super(game);
    }

    @Override
    public String stage() {
        return "after";
    }

    @Override
    protected String mood() {
        return "after";
    }

    @Override
    protected double baseIntensity() {
        return 0.0;
    }

    @Override
    protected Set<String> plan() {
        return state().getLibrary().planStage("after", state(), Config.MAX_AFTER_EVENTS);
    }

    @Override
    protected Modal intro() {
        return new InfoModal("Recovery (Pagbangon)", List.of(
                "The family is safe, but recovering the right way matters as much as preparing.",
                "Sickness, accidents and bad decisions are common dangers AFTER a typhoon."),
                () -> { }, "OK", Config.SAFE, 700, 320);
    }

    @Override
    protected String headerExtra() {
        return "Recovery";
    }

    @Override
    public void onEnter() {
        diorama.setWaterLevel(!state().getLocation().id().equals("hillside") ? 0.1 : 0.0);
        super.onEnter();
    }

    @Override
    protected void finish() {
        game.goTo("evaluation");
    }
}
