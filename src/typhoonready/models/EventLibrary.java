package typhoonready.models;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import typhoonready.GameState;

/** Builds the event list for each stage and evaluates it lazily as the story unfolds. */
public class EventLibrary {
    private final List<Event> events;

    public EventLibrary(List<Event> events) {
        this.events = new ArrayList<>(events);
        Set<String> ids = new HashSet<>();
        for (Event e : events) {
            if (!ids.add(e.getId())) {
                throw new IllegalArgumentException("Duplicate event ids in content.");
            }
        }
    }

    public List<Event> getEvents() {
        return events;
    }

    /** Events of one stage in story order. */
    public List<Event> forStage(String stage) {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.getStage().equals(stage)) {
                result.add(e);
            }
        }
        result.sort(Comparator.comparingInt(Event::getOrder));   // stable, like Python's sorted()
        return result;
    }

    private List<Event> candidates(String stage, GameState state, Set<String> seen, Set<String> allowed) {
        List<Event> result = new ArrayList<>();
        for (Event event : forStage(stage)) {
            if (seen.contains(event.getId()) || (allowed != null && !allowed.contains(event.getId()))) {
                continue;
            }
            if (event.applies(state)) {
                result.add(event);
            }
        }
        return result;
    }

    /**
     * The next applicable event that hasn't been played yet, or null. Conditions are checked now,
     * so earlier choices (evacuated, refused to evacuate...) change what comes next.
     */
    public Event nextEvent(String stage, GameState state, Set<String> seen, Set<String> allowed) {
        List<Event> c = candidates(stage, state, seen, allowed);
        return c.isEmpty() ? null : c.get(0);
    }

    public int remainingEstimate(String stage, GameState state, Set<String> seen, Set<String> allowed) {
        return candidates(stage, state, seen, allowed).size();
    }

    /**
     * Pick the ids allowed in a stage: the limit most important events that apply now,
     * plus every event triggered by a story flag (it may become relevant mid-stage).
     */
    public Set<String> planStage(String stage, GameState state, int limit) {
        List<Event> pool = new ArrayList<>();
        for (Event e : forStage(stage)) {
            if (e.applies(state)) {
                pool.add(e);
            }
        }
        pool.sort(Comparator.comparingInt(Event::getPriority).thenComparingInt(Event::getOrder));
        Set<String> allowed = new LinkedHashSet<>();
        for (Event e : pool.subList(0, Math.min(limit, pool.size()))) {
            allowed.add(e.getId());
        }
        for (Event e : forStage(stage)) {
            if (e.getWhen().hasFlagTrigger()) {
                allowed.add(e.getId());
            }
        }
        return allowed;
    }
}
