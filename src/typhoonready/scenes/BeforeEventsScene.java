package typhoonready.scenes;

import java.util.List;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.ui.InfoModal;
import typhoonready.ui.Modal;

/** Last decisions before the storm hits. */
public class BeforeEventsScene extends EventStageScene {

    public BeforeEventsScene(Game game) {
        super(game);
    }

    @Override
    public String stage() {
        return "before";
    }

    @Override
    protected String mood() {
        return "cloudy";
    }

    @Override
    protected double baseIntensity() {
        return 0.12;
    }

    @Override
    protected Modal intro() {
        return new InfoModal("Just a few hours left…", List.of(
                "Shopping and preparations are done. Before the typhoon arrives, you still have a few situations to face.",
                "Read each situation carefully. After every answer, you'll learn why it was right or wrong."),
                () -> { }, "OK", Config.INFO, 720, 330);
    }

    @Override
    protected String headerExtra() {
        return "Final preparations";
    }

    @Override
    protected void finish() {
        state().beginStorm();
        game.goTo("during");
    }
}
