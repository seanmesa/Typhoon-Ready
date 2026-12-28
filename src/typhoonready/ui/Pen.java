package typhoonready.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Draws in a sprite's own coordinate box (its "viewBox"). The GraphicsContext it wraps is already
 * scaled, so every number here is in sprite units. Outlines are drawn inside shapes, like pygame.
 */
public class Pen {
    private static final Pattern TOKEN = Pattern.compile("[MLQZ]|-?\\d+(?:\\.\\d+)?");
    private static final Map<String, Color> COLORS = new HashMap<>();
    private static final Map<String, List<String>> TOKENS = new HashMap<>();

    private final GraphicsContext g;

    public Pen(GraphicsContext g) {
        this.g = g;
    }

    private static Color color(String hex) {
        return COLORS.computeIfAbsent(hex, Color::web);
    }

    private static List<String> tokens(String d) {
        return TOKENS.computeIfAbsent(d, key -> {
            List<String> result = new ArrayList<>();
            Matcher m = TOKEN.matcher(key);
            while (m.find()) {
                result.add(m.group());
            }
            return result;
        });
    }

    /** Tiny SVG path parser supporting absolute M, L, Q and Z. Starts a new path on g. */
    private void tracePath(String d, boolean close) {
        List<String> tokens = tokens(d);
        g.beginPath();
        String cmd = "M";
        boolean started = false;
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (t.equals("M") || t.equals("L") || t.equals("Q") || t.equals("Z")) {
                cmd = t;
                i++;
                if (cmd.equals("Z")) {
                    break;
                }
                continue;
            }
            if (cmd.equals("M") || cmd.equals("L")) {
                double x = Double.parseDouble(tokens.get(i));
                double y = Double.parseDouble(tokens.get(i + 1));
                if (!started) {
                    g.moveTo(x, y);
                    started = true;
                } else {
                    g.lineTo(x, y);
                }
                i += 2;
            } else if (cmd.equals("Q")) {
                g.quadraticCurveTo(Double.parseDouble(tokens.get(i)), Double.parseDouble(tokens.get(i + 1)),
                        Double.parseDouble(tokens.get(i + 2)), Double.parseDouble(tokens.get(i + 3)));
                i += 4;
            }
        }
        if (close) {
            g.closePath();
        }
    }

    // --- shapes ----------------------------------------------------------------
    public void rect(double x, double y, double w, double h, String color, double r, double width) {
        if (width > 0) {
            Draw.strokeRect(g, color(color), x, y, w, h, width, r);
        } else {
            Draw.fillRect(g, color(color), x, y, w, h, r);
        }
    }

    public void rect(double x, double y, double w, double h, String color, double r) {
        rect(x, y, w, h, color, r, 0);
    }

    public void rect(double x, double y, double w, double h, String color) {
        rect(x, y, w, h, color, 0, 0);
    }

    /** A filled rectangle with an outline. */
    public void framed(double x, double y, double w, double h, String fill, String edge, double ew, double r) {
        rect(x, y, w, h, fill, r);
        rect(x, y, w, h, edge, r, ew);
    }

    public void framed(double x, double y, double w, double h, String fill, String edge, double ew) {
        framed(x, y, w, h, fill, edge, ew, 2);
    }

    public void circle(double cx, double cy, double r, String color, double width) {
        if (width > 0) {
            Draw.strokeCircle(g, color(color), cx, cy, r, width);
        } else {
            Draw.fillCircle(g, color(color), cx, cy, r);
        }
    }

    public void circle(double cx, double cy, double r, String color) {
        circle(cx, cy, r, color, 0);
    }

    public void ellipse(double cx, double cy, double rx, double ry, String color, double width) {
        if (width > 0) {
            Draw.strokeEllipse(g, color(color), cx - rx, cy - ry, 2 * rx, 2 * ry, width);
        } else {
            Draw.fillEllipse(g, color(color), cx - rx, cy - ry, 2 * rx, 2 * ry);
        }
    }

    public void ellipse(double cx, double cy, double rx, double ry, String color) {
        ellipse(cx, cy, rx, ry, color, 0);
    }

    public void poly(double[][] pts, String color, double width) {
        if (width > 0) {
            Draw.strokePolygon(g, color(color), pts, width);
        } else {
            Draw.polygon(g, color(color), pts);
        }
    }

    public void poly(double[][] pts, String color) {
        poly(pts, color, 0);
    }

    /** Fill an SVG-style path. */
    public void path(String d, String color) {
        g.setFill(color(color));
        tracePath(d, true);
        g.fill();
    }

    /** Stroke a polyline with round ends. */
    public void stroke(double[][] pts, String color, double width) {
        Draw.roundLines(g, color(color), pts, width);
    }

    /** Stroke an SVG-style path with round ends. */
    public void spath(String d, String color, double width) {
        g.setStroke(color(color));
        g.setLineWidth(Math.max(1, width));
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        tracePath(d, false);
        g.stroke();
    }

    public void line(double x1, double y1, double x2, double y2, String color, double width) {
        stroke(new double[][]{{x1, y1}, {x2, y2}}, color, width);
    }
}
