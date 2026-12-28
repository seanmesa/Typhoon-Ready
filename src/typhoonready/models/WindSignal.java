package typhoonready.models;

import javafx.scene.paint.Color;
import java.util.LinkedHashMap;
import java.util.Map;

import typhoonready.Config;

/**
 * One level of PAGASA's Tropical Cyclone Wind Signal (TCWS) system, in effect since 2022.
 *
 * @param windMax    null when there is no upper limit (Signal No. 5)
 * @param prepHours  hours the player can spend on prep tasks in the game
 */
public record WindSignal(int level, int windMin, Integer windMax, int leadHours, String windLabel,
                         String category, String categoryAbbr, String impact, int prepHours) {

    public Color color() {
        return Config.SIGNAL_COLORS.get(level);
    }

    public String windText() {
        if (windMax == null) {
            return "≥" + windMin + " km/h";
        }
        return windMin + "–" + windMax + " km/h";
    }

    public static final Map<Integer, WindSignal> SIGNALS = new LinkedHashMap<>();

    static {
        SIGNALS.put(1, new WindSignal(1, 39, 61, 36, "Strong winds", "Tropical Depression", "TD",
                "Minimal to minor threat to life and property", 20));
        SIGNALS.put(2, new WindSignal(2, 62, 88, 24, "Gale-force winds", "Tropical Storm", "TS",
                "Minor to moderate threat to life and property", 16));
        SIGNALS.put(3, new WindSignal(3, 89, 117, 18, "Storm-force winds", "Severe Tropical Storm", "STS",
                "Moderate to significant threat to life and property", 14));
        SIGNALS.put(4, new WindSignal(4, 118, 184, 12, "Typhoon-force winds", "Typhoon", "TY",
                "Significant to severe threat to life and property", 12));
        SIGNALS.put(5, new WindSignal(5, 185, null, 12, "Typhoon-force winds", "Super Typhoon", "STY",
                "Extreme threat to life and property", 10));
    }
}
