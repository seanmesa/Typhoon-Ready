package typhoonready.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A community type. Each one has its own main hazard and evacuation story. */
public record Location(String id, String name, String hazard, String description, String evacCenter,
                       String forcedReason, List<String> relevantTasks, List<String> hazards) {

    public static final Map<String, Location> LOCATIONS = new LinkedHashMap<>();

    static {
        LOCATIONS.put("coastal", new Location(
                "coastal",
                "Coastal barangay",
                "Storm surge and strong winds",
                "A stilt house near the sea. The family fishes for a living.",
                "the Barangay Hall (2nd floor) by the highway",
                "There's a Storm Surge Warning for our coast!",
                List.of("bulletin", "evac_route", "tie_roof", "cover_windows", "raise_items",
                        "docs_pack", "trim_trees", "fill_water", "charge"),
                List.of("wire", "flood", "debris", "tire", "tree")));
        LOCATIONS.put("riverside", new Location(
                "riverside",
                "Riverside urban",
                "River flooding and flash floods",
                "A concrete row house beside a river in the city.",
                "the elementary school's covered court",
                "The river has reached 3rd alarm!",
                List.of("bulletin", "evac_route", "raise_items", "clear_drain", "docs_pack",
                        "charge", "fill_water", "tie_roof"),
                List.of("wire", "flood", "debris", "tire", "crack")));
        LOCATIONS.put("hillside", new Location(
                "hillside",
                "Hillside / upland",
                "Rain-induced landslide",
                "A house on a mountainside, near a creek.",
                "the multi-purpose hall in the lowland town center",
                "The landslide threat in our sitio is now high!",
                List.of("bulletin", "evac_route", "check_slope", "clear_drain", "tie_roof",
                        "docs_pack", "charge", "fill_water", "trim_trees"),
                List.of("wire", "slide", "debris", "tire", "crack")));
    }
}
