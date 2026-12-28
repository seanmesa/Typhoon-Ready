package typhoonready.ui;

/** An immutable screen rectangle with pygame-style helpers (center, inflate, anchors). */
public final class Rect {
    public final int x;
    public final int y;
    public final int w;
    public final int h;

    public Rect(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    /** A rectangle of size w x h placed so that its anchor point is at (px, py). */
    public static Rect anchored(String anchor, int px, int py, int w, int h) {
        switch (anchor) {
            case "topleft": return new Rect(px, py, w, h);
            case "midtop": return new Rect(px - w / 2, py, w, h);
            case "topright": return new Rect(px - w, py, w, h);
            case "midleft": return new Rect(px, py - h / 2, w, h);
            case "center": return new Rect(px - w / 2, py - h / 2, w, h);
            case "midright": return new Rect(px - w, py - h / 2, w, h);
            case "bottomleft": return new Rect(px, py - h, w, h);
            case "midbottom": return new Rect(px - w / 2, py - h, w, h);
            case "bottomright": return new Rect(px - w, py - h, w, h);
            default: throw new IllegalArgumentException("Unknown anchor: " + anchor);
        }
    }

    /** A rectangle of size w x h centered on (cx, cy). */
    public static Rect centered(int cx, int cy, int w, int h) {
        return anchored("center", cx, cy, w, h);
    }

    public int left() {
        return x;
    }

    public int top() {
        return y;
    }

    public int right() {
        return x + w;
    }

    public int bottom() {
        return y + h;
    }

    public int centerX() {
        return x + w / 2;
    }

    public int centerY() {
        return y + h / 2;
    }

    public Rect move(int dx, int dy) {
        return new Rect(x + dx, y + dy, w, h);
    }

    public Rect withY(int newY) {
        return new Rect(x, newY, w, h);
    }

    public Rect withHeight(int newH) {
        return new Rect(x, y, w, newH);
    }

    /** Grow (or shrink) the rectangle around its center. */
    public Rect inflate(int dw, int dh) {
        return new Rect(x - dw / 2, y - dh / 2, w + dw, h + dh);
    }

    public boolean contains(int px, int py) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }
}
