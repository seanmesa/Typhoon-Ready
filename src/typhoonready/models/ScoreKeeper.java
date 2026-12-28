package typhoonready.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import typhoonready.Config;
import typhoonready.GameState;

/** Records every decision. The final ScoreCard is computed from the GameState at the end. */
public class ScoreKeeper {

    /** One recorded decision. percent is how good the answer was, 0..100. */
    public record Decision(String stage, String eventId, String quality, int percent) {
    }

    /** Percent earned by a quality: good 100, ok 50, bad 0. */
    public static int percentFor(String quality) {
        return 100 * Config.QUALITY_POINTS.get(quality) / Config.QUALITY_POINTS.get("good");
    }

    /** Quality label for a 0..100 answer score (used by ranking questions). */
    public static String qualityFor(int percent) {
        return percent >= 80 ? "good" : percent >= 50 ? "ok" : "bad";
    }

    private record Grade(int cutoff, String grade, String title) {
    }

    private static final List<Grade> GRADES = List.of(
            new Grade(90, "S", "Bayani ng Barangay (Barangay Hero)"),
            new Grade(80, "A", "Ready Neighbor"),
            new Grade(70, "B", "Alert Resident"),
            new Grade(60, "C", "Somewhat Prepared"),
            new Grade(0, "D", "Still Needs Practice"));

    /** A category score together with notes explaining what lowered it. */
    public record Part(double score, List<String> notes) {
    }

    private final List<Decision> decisions = new ArrayList<>();

    public static double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    /** Python-style round(): halves go to the even number. */
    public static int round(double value) {
        return (int) Math.rint(value);
    }

    public int record(String stage, String eventId, String quality) {
        if (!Config.QUALITY_POINTS.containsKey(quality)) {
            throw new IllegalArgumentException("Unknown quality " + quality);
        }
        decisions.add(new Decision(stage, eventId, quality, percentFor(quality)));
        return Config.QUALITY_POINTS.get(quality);
    }

    /** Record an answer with partial credit (ranking questions). */
    public void recordPercent(String stage, String eventId, int percent) {
        int p = Math.max(0, Math.min(100, percent));
        decisions.add(new Decision(stage, eventId, qualityFor(p), p));
    }

    public List<Decision> getDecisions() {
        return decisions;
    }

    public int count(String quality) {
        int n = 0;
        for (Decision d : decisions) {
            if (d.quality().equals(quality)) {
                n++;
            }
        }
        return n;
    }

    public double decisionScore() {
        if (decisions.isEmpty()) {
            return 0.0;
        }
        double earned = 0;
        for (Decision d : decisions) {
            earned += d.percent();
        }
        return earned / decisions.size();
    }

    // --- evaluation of the player's responses ------------------------------------
    /** One group of responses in the evaluation (e.g. "Before the typhoon"). */
    public record Group(String label, int percent, int count, int good, int ok, int bad) {
    }

    private static final List<String[]> GROUPS = List.of(
            new String[]{"before", "Before the typhoon"},
            new String[]{"during", "During the typhoon"},
            new String[]{"hazard", "Hazard check (after)"},
            new String[]{"after", "Recovery (after)"});

    private static String groupOf(Decision d) {
        if (d.eventId().startsWith("hazard:")) {
            return "hazard";
        }
        return d.stage();
    }

    /** Percent score of every response group that has at least one answer, in game order. */
    public List<Group> groups() {
        List<Group> result = new ArrayList<>();
        for (String[] g : GROUPS) {
            int n = 0;
            int sum = 0;
            int good = 0;
            int ok = 0;
            int bad = 0;
            for (Decision d : decisions) {
                if (groupOf(d).equals(g[0])) {
                    n++;
                    sum += d.percent();
                    good += d.quality().equals("good") ? 1 : 0;
                    ok += d.quality().equals("ok") ? 1 : 0;
                    bad += d.quality().equals("bad") ? 1 : 0;
                }
            }
            if (n > 0) {
                result.add(new Group(g[1], round((double) sum / n), n, good, ok, bad));
            }
        }
        return result;
    }

    /** Overall evaluation of every response in the game, 0..100. */
    public int evaluationPercent() {
        return round(clamp(decisionScore()));
    }

    /** A verdict for an evaluation percent: label and short explanation. */
    public static String[] verdict(int percent) {
        if (percent >= 85) {
            return new String[]{"Excellent", "Your responses were consistently safe and well-prioritized."};
        }
        if (percent >= 70) {
            return new String[]{"Good", "Most of your responses were safe, with a few risky or half-right calls."};
        }
        if (percent >= 50) {
            return new String[]{"Fair", "About half of your responses were risky or incomplete. Review the lessons."};
        }
        return new String[]{"Poor", "Many responses would put the family in danger. Review the lessons and try again."};
    }

    // --- category formulas ---------------------------------------------------
    public static Part preparednessScore(GameState state) {
        List<String> notes = new ArrayList<>();
        Map<String, Integer> needs = state.essentials();
        Map<String, Integer> bought = state.getPurchasedSnapshot();
        double coverage = 0;
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Integer> e : needs.entrySet()) {
            int have = bought.getOrDefault(e.getKey(), 0);
            coverage += Math.min(1.0, (double) have / e.getValue());
            if (have < e.getValue()) {
                missing.add(state.getCatalog().get(e.getKey()).name());
            }
        }
        double itemCov = coverage / needs.size();
        if (!missing.isEmpty()) {
            notes.add("Missing supplies: " + String.join(", ", missing.subList(0, Math.min(4, missing.size())))
                    + (missing.size() > 4 ? "…" : ""));
        }

        double taskScore = state.taskScore();
        if (taskScore < 0.7) {
            notes.add("Many important preparations for your area were not done.");
        }

        int eligible = 0;
        int packed = 0;
        for (String id : needs.keySet()) {
            if (state.getCatalog().get(id).gobag() && bought.getOrDefault(id, 0) > 0) {
                eligible++;
                if (state.getGobagSnapshot().contains(id)) {
                    packed++;
                }
            }
        }
        double gobag = eligible > 0 ? (double) packed / eligible : 0.0;
        if (gobag < 0.6) {
            notes.add("The go-bag was too empty; it's all you have when you evacuate.");
        }
        return new Part(100 * (0.5 * itemCov + 0.35 * taskScore + 0.15 * gobag), notes);
    }

    public static Part resourceScore(GameState state) {
        List<String> notes = new ArrayList<>();
        double score = 100.0 + state.getResourceAdjust();
        Map<String, Integer> needs = state.essentials();
        Map<String, Integer> bought = state.getPurchasedSnapshot();
        List<String> wasted = new ArrayList<>();
        for (Map.Entry<String, Integer> e : bought.entrySet()) {
            String itemId = e.getKey();
            int qty = e.getValue();
            Item item = state.getCatalog().get(itemId);
            if (item.kind().equals("waste") || (item.need() != null && !state.getHousehold().hasNeed(item.need()))) {
                score -= 8 * qty;
                wasted.add(item.name());
            } else if (needs.containsKey(itemId) && qty > 2 * needs.get(itemId)) {
                score -= 5 * (qty - 2 * needs.get(itemId));
                wasted.add("too much " + item.name());
            }
        }
        if (!wasted.isEmpty()) {
            List<String> sorted = new ArrayList<>(new TreeSet<>(wasted));
            notes.add("Unneeded spending: " + String.join(", ", sorted.subList(0, Math.min(3, sorted.size()))));
        }
        int left = state.getMoneyLeftSnapshot();
        for (Map.Entry<String, Integer> e : needs.entrySet()) {
            if (bought.getOrDefault(e.getKey(), 0) < e.getValue()
                    && state.getCatalog().get(e.getKey()).price() <= left) {
                score -= 8;
            }
        }
        if (left > 0.35 * state.getInventory().getBudget()) {
            score -= 10;
            notes.add("A big part of the budget went unused while essentials were missing.");
        }
        return new Part(clamp(score), notes);
    }

    public ScoreCard compute(GameState state) {
        Part prep = preparednessScore(state);
        Part res = resourceScore(state);
        double safety = 0.5 * state.getStats().get("safety") + 0.5 * state.getHousehold().averageHealth();
        double dec = decisionScore();
        Map<String, Double> w = Config.SCORE_WEIGHTS;
        double total = w.get("preparedness") * prep.score() + w.get("decision") * dec
                + w.get("resource") * res.score() + w.get("safety") * safety;

        String reason = state.gameOverReason();
        boolean survived = reason == null;
        if (!survived) {
            total = Math.min(total, 59);
        }
        String grade = "D";
        String title = "";
        for (Grade g : GRADES) {
            if (total >= g.cutoff()) {
                grade = g.grade();
                title = g.title();
                break;
            }
        }
        if (!survived) {
            title = "Not everyone made it through safely";
        }
        List<String> notes = new ArrayList<>();
        if (reason != null) {
            notes.add(reason);
        }
        notes.addAll(prep.notes());
        notes.addAll(res.notes());
        return new ScoreCard(round(clamp(prep.score())), round(clamp(dec)), round(clamp(res.score())),
                round(clamp(safety)), round(clamp(total)), grade, title, survived, notes);
    }
}
