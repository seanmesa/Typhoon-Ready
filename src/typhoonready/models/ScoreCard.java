package typhoonready.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The final report card. */
public record ScoreCard(int preparedness, int decision, int resource, int safety, int total, String grade,
                        String title, boolean survived, List<String> notes) {

    /** The four category rows, in display order. */
    public Map<String, Integer> asRows() {
        Map<String, Integer> rows = new LinkedHashMap<>();
        rows.put("Preparedness", preparedness);
        rows.put("Decision-Making", decision);
        rows.put("Resource Mgmt", resource);
        rows.put("Safety", safety);
        return rows;
    }
}
