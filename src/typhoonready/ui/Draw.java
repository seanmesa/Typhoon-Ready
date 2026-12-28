package typhoonready.ui;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

import typhoonready.Config;

/**
 * Drawing helpers on a JavaFX {@link GraphicsContext}: text, wrapped paragraphs, cards, rounded
 * rectangles, circles, arcs, lines, stars, locks and progress bars.
 * Outlines are drawn inside the shape, like pygame does.
 */
public final class Draw {
    private Draw() {
    }

    /** Sets the drawing defaults used by every helper (smooth images, text drawn from its top-left). */
    public static void applyQuality(GraphicsContext g) {
        g.setImageSmoothing(true);
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.BASELINE);
    }

    // --------------------------------------------------------------------------- colors
    public static Color lighten(Color c, double amount) {
        return Colors.rgb(Math.min(255, (int) (Colors.red(c) + (255 - Colors.red(c)) * amount)),
                Math.min(255, (int) (Colors.green(c) + (255 - Colors.green(c)) * amount)),
                Math.min(255, (int) (Colors.blue(c) + (255 - Colors.blue(c)) * amount)));
    }

    public static Color darken(Color c, double amount) {
        return Colors.rgb(Math.max(0, (int) (Colors.red(c) * (1 - amount))),
                Math.max(0, (int) (Colors.green(c) * (1 - amount))),
                Math.max(0, (int) (Colors.blue(c) * (1 - amount))));
    }

    public static Color withAlpha(Color c, int alpha) {
        return Colors.rgb(Colors.red(c), Colors.green(c), Colors.blue(c), alpha);
    }

    public static Color statColor(double value) {
        if (value >= 60) {
            return Config.SAFE;
        }
        if (value >= 30) {
            return Config.WARN;
        }
        return Config.DANGER;
    }

    // --------------------------------------------------------------------------- text
    public static Rect text(GraphicsContext g, String text, int x, int y, int size, Color color, boolean bold, String anchor) {
        String s = Fonts.safe(text);
        Rect r = Rect.anchored(anchor, x, y, Fonts.textWidth(s, size, bold), Fonts.textHeight(size, bold));
        g.setFont(Fonts.get(size, bold));
        g.setFill(color);
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.BASELINE);
        g.fillText(s, r.x, r.y + Fonts.ascent(size, bold));
        return r;
    }

    public static Rect text(GraphicsContext g, String text, int x, int y, int size, Color color, boolean bold) {
        return text(g, text, x, y, size, color, bold, "topleft");
    }

    public static Rect text(GraphicsContext g, String text, int x, int y, int size, Color color) {
        return text(g, text, x, y, size, color, false, "topleft");
    }

    /** Size of a single line of text without drawing it. */
    public static Rect measure(String text, int x, int y, int size, boolean bold, String anchor) {
        return Rect.anchored(anchor, x, y, Fonts.textWidth(Fonts.safe(text), size, bold), Fonts.textHeight(size, bold));
    }

    /** Draw wrapped text inside rect. Returns the y coordinate after the last line. */
    public static int paragraph(GraphicsContext g, String text, Rect rect, int size, Color color, boolean bold, String align) {
        int y = rect.y;
        int height = Fonts.lineSize(size, bold);
        for (String line : Fonts.wrap(text, size, rect.w, bold)) {
            if (align.equals("center")) {
                text(g, line, rect.centerX(), y, size, color, bold, "midtop");
            } else {
                text(g, line, rect.x, y, size, color, bold, "topleft");
            }
            y += height;
        }
        return y;
    }

    public static int paragraph(GraphicsContext g, String text, Rect rect, int size, Color color) {
        return paragraph(g, text, rect, size, color, false, "left");
    }

    public static int paragraph(GraphicsContext g, String text, Rect rect, int size) {
        return paragraph(g, text, rect, size, Config.INK, false, "left");
    }

    public static int paragraphHeight(String text, int width, int size) {
        List<String> lines = Fonts.wrap(text, size, width, false);
        return lines.size() * Fonts.lineSize(size, false);
    }

    // --------------------------------------------------------------------------- paths
    private static double clampRadius(double r, double w, double h) {
        return Math.max(0, Math.min(r, Math.min(w, h) / 2));
    }

    /** Start a new path through the given points. Call g.fill() or g.stroke() afterwards. */
    public static void tracePath(GraphicsContext g, double[][] pts, boolean closed) {
        g.beginPath();
        g.moveTo(pts[0][0], pts[0][1]);
        for (int i = 1; i < pts.length; i++) {
            g.lineTo(pts[i][0], pts[i][1]);
        }
        if (closed) {
            g.closePath();
        }
    }

    /** A rectangle path with a different radius for each corner (top-left, top-right, bottom-right, bottom-left). */
    private static void traceCorners(GraphicsContext g, double x, double y, double w, double h, double tl, double tr,
                                     double br, double bl) {
        tl = clampRadius(tl, w, h);
        tr = clampRadius(tr, w, h);
        br = clampRadius(br, w, h);
        bl = clampRadius(bl, w, h);
        g.beginPath();
        g.moveTo(x + tl, y);
        g.lineTo(x + w - tr, y);
        g.quadraticCurveTo(x + w, y, x + w, y + tr);
        g.lineTo(x + w, y + h - br);
        g.quadraticCurveTo(x + w, y + h, x + w - br, y + h);
        g.lineTo(x + bl, y + h);
        g.quadraticCurveTo(x, y + h, x, y + h - bl);
        g.lineTo(x, y + tl);
        g.quadraticCurveTo(x, y, x + tl, y);
        g.closePath();
    }

    private static void setStroke(GraphicsContext g, Color color, double width, StrokeLineCap cap, StrokeLineJoin join) {
        g.setStroke(color);
        g.setLineWidth(width);
        g.setLineCap(cap);
        g.setLineJoin(join);
    }

    // --------------------------------------------------------------------------- shapes
    public static void fillRect(GraphicsContext g, Color color, Rect r, int radius) {
        fillRect(g, color, r.x, r.y, r.w, r.h, radius);
    }

    public static void fillRect(GraphicsContext g, Color color, Rect r) {
        fillRect(g, color, r, 0);
    }

    public static void fillRect(GraphicsContext g, Color color, double x, double y, double w, double h, double radius) {
        g.setFill(color);
        double r = clampRadius(radius, w, h);
        if (r <= 0) {
            g.fillRect(x, y, w, h);
        } else {
            g.fillRoundRect(x, y, w, h, 2 * r, 2 * r);
        }
    }

    /** Outline drawn inside the rectangle, width pixels thick. */
    public static void strokeRect(GraphicsContext g, Color color, Rect r, int width, int radius) {
        strokeRect(g, color, r.x, r.y, r.w, r.h, width, radius);
    }

    public static void strokeRect(GraphicsContext g, Color color, double x, double y, double w, double h, double width,
                                  double radius) {
        double half = width / 2.0;
        setStroke(g, color, width, StrokeLineCap.SQUARE, StrokeLineJoin.MITER);
        double rw = w - width;
        double rh = h - width;
        double r = clampRadius(Math.max(0, radius - half), rw, rh);
        if (r <= 0) {
            g.strokeRect(x + half, y + half, rw, rh);
        } else {
            g.strokeRoundRect(x + half, y + half, rw, rh, 2 * r, 2 * r);
        }
    }

    public static void fillCorners(GraphicsContext g, Color color, Rect r, int tl, int tr, int br, int bl) {
        g.setFill(color);
        traceCorners(g, r.x, r.y, r.w, r.h, tl, tr, br, bl);
        g.fill();
    }

    public static void fillCircle(GraphicsContext g, Color color, double cx, double cy, double r) {
        g.setFill(color);
        g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
    }

    public static void strokeCircle(GraphicsContext g, Color color, double cx, double cy, double r, double width) {
        double half = width / 2.0;
        setStroke(g, color, width, StrokeLineCap.SQUARE, StrokeLineJoin.MITER);
        g.strokeOval(cx - r + half, cy - r + half, 2 * r - width, 2 * r - width);
    }

    public static void fillEllipse(GraphicsContext g, Color color, double x, double y, double w, double h) {
        g.setFill(color);
        g.fillOval(x, y, w, h);
    }

    /** Ellipse outline drawn inside the box (x, y, w, h). */
    public static void strokeEllipse(GraphicsContext g, Color color, double x, double y, double w, double h,
                                     double width) {
        double half = width / 2.0;
        setStroke(g, color, width, StrokeLineCap.SQUARE, StrokeLineJoin.MITER);
        g.strokeOval(x + half, y + half, w - width, h - width);
    }

    /** Arc inside the box (x, y, w, h); angles in radians, counter-clockwise from 3 o'clock. */
    public static void arc(GraphicsContext g, Color color, double x, double y, double w, double h, double start,
                           double stop, double width) {
        double half = width / 2.0;
        setStroke(g, color, width, StrokeLineCap.BUTT, StrokeLineJoin.ROUND);
        g.strokeArc(x + half, y + half, w - width, h - width, Math.toDegrees(start), Math.toDegrees(stop - start),
                ArcType.OPEN);
    }

    public static void polygon(GraphicsContext g, Color color, double[][] pts) {
        g.setFill(color);
        tracePath(g, pts, true);
        g.fill();
    }

    /** Outline of a closed polygon. */
    public static void strokePolygon(GraphicsContext g, Color color, double[][] pts, double width) {
        setStroke(g, color, width, StrokeLineCap.BUTT, StrokeLineJoin.MITER);
        tracePath(g, pts, true);
        g.stroke();
    }

    public static void lines(GraphicsContext g, Color color, double[][] pts, double width) {
        setStroke(g, color, width, StrokeLineCap.BUTT, StrokeLineJoin.ROUND);
        tracePath(g, pts, false);
        g.stroke();
    }

    /** A polyline with round ends. */
    public static void roundLines(GraphicsContext g, Color color, double[][] pts, double width) {
        setStroke(g, color, Math.max(1, width), StrokeLineCap.ROUND, StrokeLineJoin.ROUND);
        tracePath(g, pts, false);
        g.stroke();
    }

    public static void line(GraphicsContext g, Color color, double x1, double y1, double x2, double y2, double width) {
        lines(g, color, new double[][]{{x1, y1}, {x2, y2}}, width);
    }

    /** Fill the whole of r with a translucent color. */
    public static void shade(GraphicsContext g, Color color, int alpha, Rect r) {
        g.setFill(withAlpha(color, alpha));
        g.fillRect(r.x, r.y, r.w, r.h);
    }

    /** Run drawing code with everything made translucent (alpha 0-255). */
    public static void withOpacity(GraphicsContext g, int alpha, Runnable drawing) {
        g.save();
        g.setGlobalAlpha(g.getGlobalAlpha() * Math.max(0, Math.min(255, alpha)) / 255.0);
        drawing.run();
        g.restore();
    }

    /** Run drawing code clipped to a rectangle. */
    public static void clipped(GraphicsContext g, Rect r, Runnable drawing) {
        g.save();
        g.beginPath();
        g.rect(r.x, r.y, r.w, r.h);
        g.closePath();
        g.clip();
        drawing.run();
        g.restore();
    }

    // --------------------------------------------------------------------------- widgets
    public static void card(GraphicsContext g, Rect rect, Color color, int radius, Color border, int borderW, boolean shadow) {
        if (shadow) {
            fillRect(g, color.equals(Config.NIGHT) ? Config.BLACK : Config.LINE, rect.move(0, 4), radius);
        }
        fillRect(g, color, rect, radius);
        if (border != null) {
            strokeRect(g, border, rect, borderW, radius);
        }
    }

    public static void card(GraphicsContext g, Rect rect, Color color, int radius) {
        card(g, rect, color, radius, null, 3, true);
    }

    public static void card(GraphicsContext g, Rect rect, Color color, int radius, Color border) {
        card(g, rect, color, radius, border, 3, true);
    }

    public static void lock(GraphicsContext g, int cx, int cy, int size) {
        Color color = Config.MUTED;
        fillRect(g, color, cx - size / 2.0, cy - size / 6, size, size * 2 / 3, 3);
        arc(g, color, cx - size / 3, cy - size / 2 - 2, size * 2 / 3, size * 2 / 3, 0, 3.15, 3);
    }

    public static void star(GraphicsContext g, double cx, double cy, double radius, Color color) {
        double[][] pts = new double[10][];
        for (int k = 0; k < 10; k++) {
            double r = k % 2 == 0 ? radius : radius * 0.45;
            double a = -Math.PI / 2 + k * Math.PI / 5;
            pts[k] = new double[]{cx + Math.cos(a) * r, cy + Math.sin(a) * r};
        }
        polygon(g, color, pts);
    }

    public static void progressBar(GraphicsContext g, Rect rect, double value, double maximum, Color color, Color bg) {
        int radius = rect.h / 2;
        fillRect(g, bg, rect, radius);
        double frac = Math.max(0.0, Math.min(1.0, maximum != 0 ? value / maximum : 0));
        if (frac > 0) {
            int width = Math.max(rect.h, (int) (rect.w * frac));
            fillRect(g, color, new Rect(rect.x, rect.y, width, rect.h), radius);
        }
    }

    public static void progressBar(GraphicsContext g, Rect rect, double value, double maximum, Color color) {
        progressBar(g, rect, value, maximum, color, Colors.rgb(51, 51, 68));
    }
}
