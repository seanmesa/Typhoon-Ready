package typhoonready.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import typhoonready.GameState;

/** A decision card: a situation, its choices, and when it applies. */
public class Event {
    private final String id;
    private final String stage;
    private final int order;
    private final String title;
    private final String body;
    private final List<Choice> choices = new ArrayList<>();
    private final List<Variant> variants = new ArrayList<>();
    private Conditions when = Conditions.when();
    private String kind = "alert";      // info | alert | danger | calm
    private int priority = 2;           // lower number is more important (used when trimming)
    // Ranking ("arrange by priority") events: every option is acceptable; only the order is scored.
    private final List<RankItem> rankItems = new ArrayList<>();   // listed in the IDEAL order (top first)
    private String rankFeedback = "";
    private String rankTip = "";
    private final Map<String, Double> rankEffects = new java.util.LinkedHashMap<>();

    /** One option in a ranking question, with the reason for its ideal position. */
    public record RankItem(String text, String why) {
    }

    public Event(String id, String stage, int order, String title, String body) {
        this.id = id;
        this.stage = stage;
        this.order = order;
        this.title = title;
        this.body = body;
    }

    // --- builder methods used by data/Content ---------------------------------
    public Event kind(String value) {
        kind = value;
        return this;
    }

    public Event priority(int value) {
        priority = value;
        return this;
    }

    public Event when(Conditions value) {
        when = value;
        return this;
    }

    public Event variant(Variant value) {
        variants.add(value);
        return this;
    }

    public Event choice(Choice value) {
        choices.add(value);
        return this;
    }

    /** Add a ranking option. Call in the ideal order, highest priority first. */
    public Event rankItem(String text, String why) {
        rankItems.add(new RankItem(text, why));
        kind = "rank";
        return this;
    }

    /** The lesson shown after a ranking question, plus an optional tip. */
    public Event rankLesson(String feedback, String tip) {
        rankFeedback = feedback;
        rankTip = tip;
        return this;
    }

    /** Stat effect for a well-ordered answer (a poorly ordered one gets the opposite). */
    public Event rankEffect(String key, double amount) {
        rankEffects.put(key, amount);
        return this;
    }

    // --- getters -----------------------------------------------------------------
    public boolean isRanking() {
        return !rankItems.isEmpty();
    }

    public List<RankItem> getRankItems() {
        return rankItems;
    }

    public String getRankFeedback() {
        return rankFeedback;
    }

    public String getRankTip() {
        return rankTip;
    }

    public Map<String, Double> getRankEffects() {
        return rankEffects;
    }

    /**
     * How close a player's order is to the ideal order, 0..1. order holds indexes into getRankItems()
     * in the player's arrangement (top first). Uses the Spearman footrule distance, so an item one
     * place off costs little and a top priority dropped to the bottom costs a lot.
     */
    public double rankAccuracy(List<Integer> order) {
        int n = rankItems.size();
        if (n < 2) {
            return 1.0;
        }
        int distance = 0;
        for (int pos = 0; pos < order.size(); pos++) {
            distance += Math.abs(order.get(pos) - pos);
        }
        int worst = (n * n) / 2;
        return Math.max(0.0, 1.0 - (double) distance / worst);
    }

    public String getId() {
        return id;
    }

    public String getStage() {
        return stage;
    }

    public int getOrder() {
        return order;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public List<Variant> getVariants() {
        return variants;
    }

    public Conditions getWhen() {
        return when;
    }

    public String getKind() {
        return kind;
    }

    public int getPriority() {
        return priority;
    }

    // --- logic -------------------------------------------------------------------
    public boolean applies(GameState state) {
        return when.check(state);
    }

    public List<Variant> activeVariants(GameState state) {
        List<Variant> result = new ArrayList<>();
        for (Variant v : variants) {
            if (v.getWhen().check(state)) {
                result.add(v);
            }
        }
        return result;
    }

    public String renderTitle(GameState state) {
        return fill(title, state.textContext());
    }

    public String renderBody(GameState state) {
        String text = fill(body, state.textContext());
        List<String> extras = new ArrayList<>();
        for (Variant v : activeVariants(state)) {
            extras.add(v.getAppend());
        }
        return (text + " " + String.join(" ", extras)).strip();
    }

    /** Replace {name} placeholders with values from context. */
    public static String fill(String template, Map<String, String> context) {
        String result = template;
        for (Map.Entry<String, String> e : context.entrySet()) {
            result = result.replace("{" + e.getKey() + "}", e.getValue());
        }
        return result;
    }
}
