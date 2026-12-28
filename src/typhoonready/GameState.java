package typhoonready;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import typhoonready.data.Content;
import typhoonready.models.Choice;
import typhoonready.models.Event;
import typhoonready.models.EventLibrary;
import typhoonready.models.Household;
import typhoonready.models.Inventory;
import typhoonready.models.Item;
import typhoonready.models.Location;
import typhoonready.models.Member;
import typhoonready.models.ScoreKeeper;
import typhoonready.models.Task;
import typhoonready.models.Typhoon;
import typhoonready.models.Variant;
import typhoonready.models.WindSignal;

/** GameState is the single source of truth for one playthrough. */
public class GameState {

    /** Raised when a prep task cannot be done. The message is shown to the player. */
    public static class TaskException extends RuntimeException {
        public TaskException(String message) {
            super(message);
        }
    }

    /** One line in the lessons review. */
    public record LogEntry(String stage, String title, String choice, String quality, String feedback, String tip) {
    }

    /** A stat change shown to the player, e.g. "+5 Safety". */
    public record StatDelta(String label, int amount) {
    }

    /** What happened after a choice. */
    public record Outcome(String quality, String feedback, String tip, List<StatDelta> deltas) {
    }

    /** Result of checking whether a task can be done now. */
    public record TaskCheck(boolean ok, String reason) {
    }

    public static final Map<String, String> STAT_LABELS = Map.of(
            "safety", "Safety", "morale", "Morale", "supplies", "Supplies",
            "health", "Health", "resource", "Resources");

    private final Random rng;
    private final Location location;
    private final WindSignal signal;
    private final Household household;
    private final Typhoon typhoon;

    private final Map<String, Item> catalog = new LinkedHashMap<>();
    private final Map<String, Task> tasks = new LinkedHashMap<>();
    private final EventLibrary library;

    private final Inventory inventory;
    private int hoursLeft;
    private final Set<String> tasksDone = new LinkedHashSet<>();
    private final Set<String> flags = new LinkedHashSet<>();
    private final Map<String, Integer> stats = new LinkedHashMap<>();
    private int resourceAdjust = 0;
    private final ScoreKeeper score = new ScoreKeeper();
    private final List<LogEntry> log = new ArrayList<>();
    private double stormProgress = 0.0;
    private double waterLevel = 0.0;       // 0..1, shown in the During scene
    // Snapshots taken when the storm starts, used for scoring
    private Map<String, Integer> purchasedSnapshot = new LinkedHashMap<>();
    private Set<String> gobagSnapshot = new LinkedHashSet<>();
    private int moneyLeftSnapshot;

    public GameState(Location location, WindSignal signal, Household household, String typhoonName, Random rng) {
        this.rng = rng != null ? rng : new Random();
        this.location = location;
        this.signal = signal;
        this.household = household;
        this.typhoon = new Typhoon(typhoonName, signal, location);

        for (Item item : Content.items()) {
            catalog.put(item.id(), item);
        }
        for (Task task : Content.tasks()) {
            tasks.put(task.id(), task);
        }
        this.library = new EventLibrary(Content.events());

        this.inventory = new Inventory(catalog, computeBudget());
        this.hoursLeft = signal.prepHours();
        stats.put("safety", Config.STAT_START_SAFETY);
        stats.put("morale", Config.STAT_START_MORALE);
        stats.put("supplies", 0);
        this.moneyLeftSnapshot = inventory.getBudget();
    }

    public GameState(Location location, WindSignal signal, Household household, String typhoonName) {
        this(location, signal, household, typhoonName, null);
    }

    // ------------------------------------------------------------------ getters
    public Random getRng() {
        return rng;
    }

    public Location getLocation() {
        return location;
    }

    public WindSignal getSignal() {
        return signal;
    }

    public Household getHousehold() {
        return household;
    }

    public Typhoon getTyphoon() {
        return typhoon;
    }

    public Map<String, Item> getCatalog() {
        return catalog;
    }

    public Map<String, Task> getTasks() {
        return tasks;
    }

    public EventLibrary getLibrary() {
        return library;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public int getHoursLeft() {
        return hoursLeft;
    }

    public Set<String> getTasksDone() {
        return tasksDone;
    }

    public Set<String> getFlags() {
        return flags;
    }

    public Map<String, Integer> getStats() {
        return stats;
    }

    public int getResourceAdjust() {
        return resourceAdjust;
    }

    public ScoreKeeper getScore() {
        return score;
    }

    public List<LogEntry> getLog() {
        return log;
    }

    public double getStormProgress() {
        return stormProgress;
    }

    public void setStormProgress(double value) {
        stormProgress = value;
    }

    public double getWaterLevel() {
        return waterLevel;
    }

    public Map<String, Integer> getPurchasedSnapshot() {
        return purchasedSnapshot;
    }

    public Set<String> getGobagSnapshot() {
        return gobagSnapshot;
    }

    public int getMoneyLeftSnapshot() {
        return moneyLeftSnapshot;
    }

    // ------------------------------------------------------------------ needs
    /** How many of each item the family needs, in display order. */
    public Map<String, Integer> essentials() {
        int people = household.peopleCount();
        Map<String, Integer> needs = new LinkedHashMap<>();
        needs.put("water", people);
        needs.put("food", (int) Math.ceil(people / 2.0));
        for (String id : List.of("flashlight", "batteries", "radio", "firstaid", "docs", "whistle", "hygiene")) {
            needs.put(id, 1);
        }
        for (Item item : catalog.values()) {
            if (item.need() != null && household.hasNeed(item.need())) {
                needs.put(item.id(), 1);
            }
        }
        return needs;
    }

    public int computeBudget() {
        int cost = 0;
        for (Map.Entry<String, Integer> e : essentials().entrySet()) {
            cost += catalog.get(e.getKey()).price() * e.getValue();
        }
        int budget = (int) (Math.ceil((cost + 600) / 100.0) * 100);
        return Math.max(3000, Math.min(5000, budget));
    }

    // ------------------------------------------------------------------ items
    /** After evacuating, only what is in the go-bag is with you. */
    public boolean hasItem(String itemId) {
        if (flags.contains("evacuated")) {
            return inventory.isPacked(itemId);
        }
        return inventory.has(itemId);
    }

    public String describeToken(String token) {
        int colon = token.indexOf(':');
        String kind = colon < 0 ? token : token.substring(0, colon);
        String value = colon < 0 ? "" : token.substring(colon + 1);
        if (kind.equals("item") && catalog.containsKey(value)) {
            String where = flags.contains("evacuated") ? " (in the go-bag)" : "";
            return catalog.get(value).name() + where;
        }
        if (kind.equals("task") && tasks.containsKey(value)) {
            return "done '" + tasks.get(value).name() + "'";
        }
        if (token.contains(" o ")) {
            List<String> parts = new ArrayList<>();
            for (String t : token.split(" o ")) {
                parts.add(describeToken(t));
            }
            return String.join(" o ", parts);
        }
        return value;
    }

    // ------------------------------------------------------------------ tasks
    public TaskCheck taskAvailable(String taskId) {
        Task task = tasks.get(taskId);
        if (tasksDone.contains(taskId)) {
            return new TaskCheck(true, "");
        }
        if (task.hours() > hoursLeft) {
            return new TaskCheck(false, "Not enough time (needs " + task.hours() + "h, you have " + hoursLeft + "h).");
        }
        if (task.requiresItem() != null && !inventory.has(task.requiresItem())) {
            return new TaskCheck(false, "You need " + catalog.get(task.requiresItem()).name() + " first.");
        }
        return new TaskCheck(true, "");
    }

    /** Do or undo a prep task. Returns true when the task ends up done. Throws TaskException. */
    public boolean toggleTask(String taskId) {
        if (!tasks.containsKey(taskId)) {
            throw new TaskException("Unknown task " + taskId);
        }
        Task task = tasks.get(taskId);
        if (tasksDone.contains(taskId)) {
            tasksDone.remove(taskId);
            hoursLeft += task.hours();
            return false;
        }
        TaskCheck check = taskAvailable(taskId);
        if (!check.ok()) {
            throw new TaskException(check.reason());
        }
        tasksDone.add(taskId);
        hoursLeft -= task.hours();
        return true;
    }

    /** Return an item. Undo any task that needed it, giving the hours back. */
    public Item refundItem(String itemId) {
        Item item = inventory.refund(itemId);
        if (!inventory.has(itemId)) {
            for (Task task : tasks.values()) {
                if (itemId.equals(task.requiresItem()) && tasksDone.contains(task.id())) {
                    toggleTask(task.id());
                }
            }
        }
        return item;
    }

    /** Share of the location's relevant tasks completed, relative to what fit in the time. */
    public double taskScore() {
        List<Task> relevant = new ArrayList<>();
        for (String id : location.relevantTasks()) {
            if (tasks.containsKey(id)) {
                relevant.add(tasks.get(id));
            }
        }
        List<Task> byHours = new ArrayList<>(relevant);
        byHours.sort(Comparator.comparingInt(Task::hours));
        int hours = signal.prepHours();
        int achievable = 0;
        for (Task task : byHours) {
            if (task.hours() <= hours) {
                hours -= task.hours();
                achievable++;
            }
        }
        int done = 0;
        for (Task t : relevant) {
            if (tasksDone.contains(t.id())) {
                done++;
            }
        }
        return achievable > 0 ? Math.min(1.0, (double) done / achievable) : 1.0;
    }

    // ------------------------------------------------------------------ stage transitions
    public void beginStorm() {
        purchasedSnapshot = new LinkedHashMap<>();
        for (String id : inventory.ownedIds()) {
            purchasedSnapshot.put(id, inventory.count(id));
        }
        gobagSnapshot = new LinkedHashSet<>(inventory.gobagIds());
        moneyLeftSnapshot = inventory.moneyLeft();
        Map<String, Integer> needs = essentials();
        double cov = 0;
        for (Map.Entry<String, Integer> e : needs.entrySet()) {
            cov += Math.min(1.0, (double) inventory.count(e.getKey()) / e.getValue());
        }
        cov /= needs.size();
        stats.put("supplies", ScoreKeeper.round(100 * cov));
    }

    // ------------------------------------------------------------------ text
    public Map<String, String> textContext() {
        Map<String, String> ctx = new LinkedHashMap<>();
        ctx.put("typhoon", typhoon.displayName());
        ctx.put("signal", String.valueOf(signal.level()));
        ctx.put("location", location.name());
        ctx.put("evac_center", location.evacCenter());
        ctx.put("forced_reason", location.forcedReason());
        return ctx;
    }

    // ------------------------------------------------------------------ effects
    public List<StatDelta> applyEffects(Map<String, Double> effects) {
        List<StatDelta> deltas = new ArrayList<>();
        for (Map.Entry<String, Double> e : effects.entrySet()) {
            String key = e.getKey();
            double raw = e.getValue();
            int amount = (int) raw;
            if (key.equals("safety") || key.equals("morale") || key.equals("supplies")) {
                int before = stats.get(key);
                stats.put(key, Math.max(0, Math.min(100, before + amount)));
                deltas.add(new StatDelta(STAT_LABELS.get(key), stats.get(key) - before));
            } else if (key.equals("health")) {
                household.changeHealthAll(amount);
                deltas.add(new StatDelta(STAT_LABELS.get("health"), amount));
            } else if (key.equals("resource")) {
                resourceAdjust += amount;
                deltas.add(new StatDelta(STAT_LABELS.get("resource"), amount));
            } else if (key.startsWith("h:")) {
                Member member = household.byRole(key.substring(2));
                if (member != null) {
                    deltas.add(new StatDelta(member.shortName(), member.changeHealth(amount)));
                }
            } else if (key.equals("water_level")) {
                waterLevel = Math.max(0.0, Math.min(1.0, waterLevel + raw));
            } else {
                throw new IllegalArgumentException("Unknown effect key: " + key);
            }
        }
        deltas.removeIf(d -> d.amount() == 0);
        return deltas;
    }

    /** Apply preparation-based variant effects once, when an event first appears. */
    public List<StatDelta> showEvent(Event event) {
        List<StatDelta> deltas = new ArrayList<>();
        for (Variant variant : event.activeVariants(this)) {
            deltas.addAll(applyEffects(variant.getEffects()));
        }
        return deltas;
    }

    public Outcome choose(String stage, Event event, Choice choice) {
        Choice.Availability availability = choice.availability(this);
        if (!availability.available()) {
            throw new IllegalArgumentException(availability.reason());
        }
        for (String itemId : choice.getConsumes()) {
            inventory.use(itemId);
        }
        flags.addAll(choice.getSetFlags());
        List<StatDelta> deltas = applyEffects(choice.getEffects());
        score.record(stage, event.getId(), choice.getQuality());
        log.add(new LogEntry(stage, event.renderTitle(this), choice.getText(), choice.getQuality(),
                choice.getFeedback(), choice.getTip()));
        return new Outcome(choice.getQuality(), choice.getFeedback(), choice.getTip(), deltas);
    }

    /** Result of a ranking question. */
    public record RankOutcome(int percent, String quality, List<Integer> order, List<StatDelta> deltas) {
    }

    /** Score a ranking ("arrange by priority") answer. order = indexes into the event's rank items, top first. */
    public RankOutcome chooseRanking(String stage, Event event, List<Integer> order) {
        int percent = ScoreKeeper.round(100 * event.rankAccuracy(order));
        String quality = ScoreKeeper.qualityFor(percent);
        Map<String, Double> effects = new LinkedHashMap<>();
        double sign = quality.equals("good") ? 1 : quality.equals("bad") ? -1 : 0;
        if (sign != 0) {
            for (Map.Entry<String, Double> e : event.getRankEffects().entrySet()) {
                effects.put(e.getKey(), sign * e.getValue());
            }
        }
        List<StatDelta> deltas = applyEffects(effects);
        score.recordPercent(stage, event.getId(), percent);
        List<Event.RankItem> items = event.getRankItems();
        List<String> mine = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            mine.add((i + 1) + ". " + items.get(order.get(i)).text());
        }
        List<String> best = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            best.add((i + 1) + ". " + items.get(i).text());
        }
        log.add(new LogEntry(stage, event.renderTitle(this) + "  (" + percent + "% match)",
                "Your order: " + String.join("  ", mine), quality,
                event.getRankFeedback() + " Best order: " + String.join("  ", best), event.getRankTip()));
        return new RankOutcome(percent, quality, List.copyOf(order), deltas);
    }

    /**
     * Record one hazard-check judgment. judgedHazardous is null when the player never inspected it.
     * Calling a real hazard safe (or missing it) is bad; calling a safe thing hazardous is over-cautious (ok).
     */
    public String recordSpot(Content.Spot spot, Boolean judgedHazardous) {
        String quality;
        String verb;
        if (judgedHazardous == null) {
            quality = "bad";
            verb = "Not checked";
        } else if (judgedHazardous == spot.hazardous()) {
            quality = "good";
            verb = "You said: " + (judgedHazardous ? "Hazardous" : "Safe");
        } else {
            quality = spot.hazardous() ? "bad" : "ok";
            verb = "You said: " + (judgedHazardous ? "Hazardous" : "Safe");
        }
        score.record("after", "hazard:" + spot.id(), quality);
        String truth = spot.hazardous() ? "HAZARDOUS" : "SAFE";
        log.add(new LogEntry("after", "Check: " + spot.label() + " (" + truth + ")", verb, quality, spot.info(), ""));
        return quality;
    }

    /** Why the game ended early, or null while the family is still okay. */
    public String gameOverReason() {
        Member member = household.criticalMember();
        if (member != null) {
            return member.getName() + " was seriously hurt and has to be rushed to the hospital.";
        }
        if (stats.get("safety") <= 0) {
            return "Safety dropped to zero. You were rescued, but the family was in grave danger.";
        }
        return null;
    }
}
