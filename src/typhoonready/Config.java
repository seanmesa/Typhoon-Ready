package typhoonready;

import javafx.scene.paint.Color;
import typhoonready.ui.Colors;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global constants: window size, colors (same tokens as design/design_preview.html), timing. */
public final class Config {
    private Config() {
    }

    public static final String TITLE = "Typhoon Ready";
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    public static final int FPS = 60;

    // ---- Palette -------------------------------------------------------------
    public static final Color SKY = Colors.rgb(91, 184, 245);
    public static final Color SKY_LIGHT = Colors.rgb(191, 230, 255);
    public static final Color STORM = Colors.rgb(46, 74, 125);
    public static final Color STORM_DEEP = Colors.rgb(28, 46, 82);
    public static final Color NIGHT = Colors.rgb(15, 27, 51);
    public static final Color SEA = Colors.rgb(42, 157, 216);
    public static final Color GRASS = Colors.rgb(123, 199, 77);
    public static final Color SOIL = Colors.rgb(183, 128, 74);
    public static final Color SUN = Colors.rgb(255, 201, 60);

    public static final Color SAFE = Colors.rgb(61, 190, 110);
    public static final Color WARN = Colors.rgb(245, 166, 35);
    public static final Color DANGER = Colors.rgb(229, 72, 77);
    public static final Color INFO = Colors.rgb(76, 123, 244);
    public static final Color PURPLE = Colors.rgb(155, 107, 214);

    public static final Color RAIN_YELLOW = Colors.rgb(255, 212, 59);
    public static final Color RAIN_ORANGE = Colors.rgb(255, 140, 26);
    public static final Color RAIN_RED = Colors.rgb(224, 49, 49);

    public static final Color PAPER = Colors.rgb(255, 248, 236);
    public static final Color CARD = Colors.rgb(255, 255, 255);
    public static final Color INK = Colors.rgb(31, 41, 55);
    public static final Color MUTED = Colors.rgb(107, 114, 128);
    public static final Color LINE = Colors.rgb(232, 220, 198);
    public static final Color LOCKED = Colors.rgb(243, 244, 246);
    public static final Color GOBAG = Colors.rgb(255, 232, 163);
    public static final Color WHITE = Colors.rgb(255, 255, 255);
    public static final Color BLACK = Colors.rgb(0, 0, 0);

    public static final Color WOOD = Colors.rgb(201, 138, 75);
    public static final Color WOOD_DARK = Colors.rgb(138, 90, 43);
    public static final Color NIPA = Colors.rgb(217, 179, 91);
    public static final Color CONCRETE = Colors.rgb(169, 184, 201);
    public static final Color GI = Colors.rgb(127, 142, 163);
    public static final Color FLOOD_BROWN = Colors.rgb(139, 115, 85);

    /** Game color scale for wind signal badges (not official PAGASA colors). */
    public static final Map<Integer, Color> SIGNAL_COLORS = Map.of(
            1, Colors.rgb(76, 123, 244),
            2, Colors.rgb(42, 168, 118),
            3, Colors.rgb(245, 166, 35),
            4, Colors.rgb(229, 72, 77),
            5, Colors.rgb(123, 44, 191));

    public static final Map<String, Color> RAINFALL_COLORS = Map.of(
            "yellow", RAIN_YELLOW, "orange", RAIN_ORANGE, "red", RAIN_RED);

    public static final Map<String, Color> QUALITY_COLORS = Map.of("good", SAFE, "ok", WARN, "bad", DANGER);
    public static final Map<String, Integer> QUALITY_POINTS = Map.of("good", 10, "ok", 5, "bad", 0);
    public static final Map<String, String> QUALITY_LABELS = Map.of(
            "good", "Tama! Correct!", "ok", "Pwede na… Not bad", "bad", "Delikado! Dangerous!");

    // ---- Gameplay ------------------------------------------------------------
    public static final int STAT_START_SAFETY = 70;
    public static final int STAT_START_MORALE = 70;
    public static final int MAX_DURING_EVENTS = 12;
    public static final int MAX_AFTER_EVENTS = 7;
    public static final int HAZARD_HUNT_SECONDS = 90;

    /** Score weights, kept in display order. */
    public static final Map<String, Double> SCORE_WEIGHTS = new LinkedHashMap<>();

    static {
        SCORE_WEIGHTS.put("preparedness", 0.25);
        SCORE_WEIGHTS.put("decision", 0.30);
        SCORE_WEIGHTS.put("resource", 0.15);
        SCORE_WEIGHTS.put("safety", 0.30);
    }

    public static final String ERROR_LOG = "typhoon_ready_error.log";
}
