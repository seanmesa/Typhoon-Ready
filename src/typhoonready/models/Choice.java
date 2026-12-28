package typhoonready.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import typhoonready.GameState;

/** One answer on an event card. */
public class Choice {
    public static final List<String> VALID_QUALITIES = List.of("good", "ok", "bad");

    /** Whether a choice can be picked, and if not, why it is locked. */
    public record Availability(boolean available, String reason) {
    }

    private final String text;
    private final String quality;
    private final String feedback;
    private String tip = "";
    private final Map<String, Double> effects = new LinkedHashMap<>();
    private List<String> requires = List.of();
    private List<String> requiresAny = List.of();
    private List<String> consumes = List.of();
    private List<String> setFlags = List.of();

    public Choice(String text, String quality, String feedback) {
        if (!VALID_QUALITIES.contains(quality)) {
            throw new IllegalArgumentException("Invalid choice quality: " + quality);
        }
        this.text = text;
        this.quality = quality;
        this.feedback = feedback;
    }

    // --- builder methods used by data/Content ---------------------------------
    public Choice tip(String value) {
        tip = value;
        return this;
    }

    public Choice effect(String key, double amount) {
        effects.put(key, amount);
        return this;
    }

    public Choice requires(String... tokens) {
        requires = List.of(tokens);
        return this;
    }

    public Choice requiresAny(String... tokens) {
        requiresAny = List.of(tokens);
        return this;
    }

    public Choice consumes(String... itemIds) {
        consumes = List.of(itemIds);
        return this;
    }

    public Choice setFlags(String... flags) {
        setFlags = List.of(flags);
        return this;
    }

    // --- getters -----------------------------------------------------------------
    public String getText() {
        return text;
    }

    public String getQuality() {
        return quality;
    }

    public String getFeedback() {
        return feedback;
    }

    public String getTip() {
        return tip;
    }

    public Map<String, Double> getEffects() {
        return effects;
    }

    public List<String> getRequires() {
        return requires;
    }

    public List<String> getRequiresAny() {
        return requiresAny;
    }

    public List<String> getConsumes() {
        return consumes;
    }

    public List<String> getSetFlags() {
        return setFlags;
    }

    /** Return whether this choice is available, and the reason it is locked. */
    public Availability availability(GameState state) {
        List<String> missing = new ArrayList<>();
        for (String t : requires) {
            if (!Conditions.tokenMet(t, state)) {
                missing.add(t);
            }
        }
        if (!requiresAny.isEmpty()) {
            boolean any = false;
            for (String t : requiresAny) {
                if (Conditions.tokenMet(t, state)) {
                    any = true;
                    break;
                }
            }
            if (!any) {
                missing.add(String.join(" o ", requiresAny));
            }
        }
        if (missing.isEmpty()) {
            return new Availability(true, "");
        }
        List<String> described = new ArrayList<>();
        for (String t : missing) {
            described.add(state.describeToken(t));
        }
        return new Availability(false, "Needs: " + String.join(", ", described));
    }
}
