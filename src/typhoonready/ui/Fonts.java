package typhoonready.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Font loading, caching and text measuring for JavaFX.
 *
 * JavaFX has no FontMetrics class, so text is measured with an off-screen {@link Text} node.
 * Measurements are cached because word wrapping measures the same strings every frame.
 */
public final class Fonts {
    private Fonts() {
    }

    private static final String[] FONT_NAMES = {"Segoe UI", "Trebuchet MS", "Arial", "DejaVu Sans"};
    private static final Map<String, Font> CACHE = new HashMap<>();
    private static final Map<String, Double> WIDTHS = new HashMap<>();
    private static final Map<String, double[]> METRICS = new HashMap<>();
    private static final Text MEASURE = new Text();
    private static final String FAMILY;

    static {
        String family = "System";
        try {
            Set<String> installed = new HashSet<>(Font.getFamilies());
            for (String name : FONT_NAMES) {
                if (installed.contains(name)) {
                    family = name;
                    break;
                }
            }
        } catch (RuntimeException ignored) {
            // unusual systems: keep the default font
        }
        FAMILY = family;
    }

    public static Font get(int size, boolean bold) {
        String key = size + (bold ? "b" : "r");
        return CACHE.computeIfAbsent(key, k -> Font.font(FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
    }

    /** {ascent, descent, line height} for a font size, measured once and cached. */
    private static double[] metrics(int size, boolean bold) {
        String key = size + (bold ? "b" : "r");
        return METRICS.computeIfAbsent(key, k -> {
            MEASURE.setFont(get(size, bold));
            MEASURE.setText("Ag");
            double ascent = MEASURE.getBaselineOffset();
            double height = MEASURE.getLayoutBounds().getHeight();
            return new double[]{ascent, height - ascent, height};
        });
    }

    public static double ascent(int size, boolean bold) {
        return metrics(size, bold)[0];
    }

    /** Height of one line of text (ascent + descent). */
    public static int textHeight(int size, boolean bold) {
        double[] m = metrics(size, bold);
        return (int) Math.ceil(m[0] + m[1]);
    }

    /** Distance from one line of text to the next (pygame's get_linesize). */
    public static int lineSize(int size, boolean bold) {
        return (int) Math.ceil(metrics(size, bold)[2]);
    }

    /** JavaFX falls back to other system fonts for missing glyphs, so the text is kept as it is. */
    public static String safe(String text) {
        return text;
    }

    public static int textWidth(String text, int size, boolean bold) {
        String key = size + (bold ? "b|" : "r|") + text;
        Double cached = WIDTHS.get(key);
        if (cached == null) {
            MEASURE.setFont(get(size, bold));
            MEASURE.setText(text);
            cached = MEASURE.getLayoutBounds().getWidth();
            if (WIDTHS.size() > 20000) {
                WIDTHS.clear();
            }
            WIDTHS.put(key, cached);
        }
        return (int) Math.ceil(cached);
    }

    /** Word-wrap text to a pixel width. Explicit newlines are kept. */
    public static List<String> wrap(String text, int size, int width, boolean bold) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            String line = "";
            for (String word : paragraph.split(" ", -1)) {
                String trial = (line + " " + word).strip();
                if (textWidth(trial, size, bold) <= width || line.isEmpty()) {
                    line = trial;
                } else {
                    lines.add(line);
                    line = word;
                }
            }
            lines.add(line);
        }
        return lines;
    }
}
