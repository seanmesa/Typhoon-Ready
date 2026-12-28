package typhoonready.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Extra context that depends on preparation, e.g. "you didn't raise your appliances". */
public class Variant {
    private final Conditions when;
    private final String append;
    private final Map<String, Double> effects = new LinkedHashMap<>();

    public Variant(Conditions when, String append) {
        this.when = when;
        this.append = append;
    }

    public Variant effect(String key, double amount) {
        effects.put(key, amount);
        return this;
    }

    public Conditions getWhen() {
        return when;
    }

    public String getAppend() {
        return append;
    }

    public Map<String, Double> getEffects() {
        return effects;
    }
}
