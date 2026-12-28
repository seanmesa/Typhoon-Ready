package typhoonready.models;

import java.util.List;
import java.util.Map;

/** The (fictional) typhoon threatening the player's community. */
public class Typhoon {
    public static final List<String> TYPHOON_NAMES = List.of("Unos", "Sigwa", "Daluyong", "Bugso", "Alimpuyo", "Hanging");

    private static final Map<Integer, String> PEAK_RAIN = Map.of(
            1, "yellow", 2, "orange", 3, "orange", 4, "red", 5, "red");
    private static final List<String> ORDER = List.of("yellow", "orange", "red");

    private final String name;
    private final WindSignal signal;
    private final Location location;

    public Typhoon(String name, WindSignal signal, Location location) {
        this.name = name;
        this.signal = signal;
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public WindSignal getSignal() {
        return signal;
    }

    public Location getLocation() {
        return location;
    }

    public String displayName() {
        return "Bagyong " + name;
    }

    /** Rainfall warning level for a storm progress value between 0.0 and 1.0. */
    public String rainfallAt(double progress) {
        int peak = ORDER.indexOf(PEAK_RAIN.get(signal.level()));
        if (progress < 0.3) {
            peak = Math.max(0, peak - 1);
        }
        return ORDER.get(peak);
    }

    /** Visual storm strength from 0 to 1, used for rain, wind, and lightning. */
    public double intensityAt(double progress) {
        double base = 0.25 + 0.15 * signal.level();
        double ramp = 0.6 + 0.4 * Math.min(1.0, progress * 1.6);
        return Math.max(0.15, Math.min(1.0, base * ramp));
    }
}
