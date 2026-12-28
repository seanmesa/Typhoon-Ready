package typhoonready.models;

import java.util.Collections;
import java.util.List;

import typhoonready.GameState;

/**
 * Conditions for when an event or variant applies. An empty Conditions always matches.
 * Built with a small fluent API, e.g. {@code when().locations("coastal").minSignal(3)}.
 */
public class Conditions {
    private List<String> locations;      // null = any location
    private int minSignal = 1;
    private int maxSignal = 5;
    private List<String> needsAny;       // null = no household need required
    private List<String> ifFlags = List.of();
    private List<String> unlessFlags = List.of();
    private List<String> ifTasks = List.of();
    private List<String> unlessTasks = List.of();
    private List<String> ifItems = List.of();
    private List<String> unlessItems = List.of();
    private boolean gobagEmpty;

    /** Start an empty set of conditions. */
    public static Conditions when() {
        return new Conditions();
    }

    public Conditions locations(String... ids) {
        locations = List.of(ids);
        return this;
    }

    public Conditions minSignal(int level) {
        minSignal = level;
        return this;
    }

    public Conditions maxSignal(int level) {
        maxSignal = level;
        return this;
    }

    public Conditions needsAny(String... needs) {
        needsAny = List.of(needs);
        return this;
    }

    public Conditions ifFlags(String... flags) {
        ifFlags = List.of(flags);
        return this;
    }

    public Conditions unlessFlags(String... flags) {
        unlessFlags = List.of(flags);
        return this;
    }

    public Conditions ifTasks(String... tasks) {
        ifTasks = List.of(tasks);
        return this;
    }

    public Conditions unlessTasks(String... tasks) {
        unlessTasks = List.of(tasks);
        return this;
    }

    public Conditions ifItems(String... items) {
        ifItems = List.of(items);
        return this;
    }

    public Conditions unlessItems(String... items) {
        unlessItems = List.of(items);
        return this;
    }

    public Conditions gobagEmpty(boolean value) {
        gobagEmpty = value;
        return this;
    }

    /** True when this event is triggered by a story flag (it may become relevant mid-stage). */
    public boolean hasFlagTrigger() {
        return !ifFlags.isEmpty();
    }

    /** Return true when every condition holds for state. */
    public boolean check(GameState state) {
        if (locations != null && !locations.contains(state.getLocation().id())) {
            return false;
        }
        if (state.getSignal().level() < minSignal) {
            return false;
        }
        if (state.getSignal().level() > maxSignal) {
            return false;
        }
        if (needsAny != null && Collections.disjoint(needsAny, state.getHousehold().needs())) {
            return false;
        }
        for (String f : ifFlags) {
            if (!state.getFlags().contains(f)) {
                return false;
            }
        }
        for (String f : unlessFlags) {
            if (state.getFlags().contains(f)) {
                return false;
            }
        }
        for (String t : ifTasks) {
            if (!state.getTasksDone().contains(t)) {
                return false;
            }
        }
        for (String t : unlessTasks) {
            if (state.getTasksDone().contains(t)) {
                return false;
            }
        }
        for (String i : ifItems) {
            if (!state.hasItem(i)) {
                return false;
            }
        }
        for (String i : unlessItems) {
            if (state.hasItem(i)) {
                return false;
            }
        }
        if (gobagEmpty && !state.getInventory().gobagIds().isEmpty()) {
            return false;
        }
        return true;
    }

    /** Check a requirement token such as "item:flashlight", "task:charge" or "flag:evacuated". */
    public static boolean tokenMet(String token, GameState state) {
        int colon = token.indexOf(':');
        String kind = colon < 0 ? token : token.substring(0, colon);
        String value = colon < 0 ? "" : token.substring(colon + 1);
        switch (kind) {
            case "item":
                return state.hasItem(value);
            case "task":
                return state.getTasksDone().contains(value);
            case "flag":
                return state.getFlags().contains(value);
            default:
                throw new IllegalArgumentException("Unknown requirement token: " + token);
        }
    }
}
