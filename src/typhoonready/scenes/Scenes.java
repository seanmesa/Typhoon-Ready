package typhoonready.scenes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import typhoonready.Game;

/** Scene registry. Game.goTo(name) looks scenes up here, so scenes never refer to each other. */
public final class Scenes {
    private Scenes() {
    }

    public static final Map<String, Function<Game, Scene>> SCENES = new LinkedHashMap<>();

    static {
        SCENES.put("title", TitleScene::new);
        SCENES.put("howto", HowToScene::new);
        SCENES.put("setup", SetupScene::new);
        SCENES.put("before", BeforeScene::new);
        SCENES.put("before_events", BeforeEventsScene::new);
        SCENES.put("during", DuringScene::new);
        SCENES.put("hazard", HazardHuntScene::new);
        SCENES.put("after_events", AfterEventsScene::new);
        SCENES.put("evaluation", EvaluationScene::new);
        SCENES.put("results", ResultsScene::new);
        SCENES.put("lessons", LessonsScene::new);
    }
}
