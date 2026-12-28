package typhoonready.ui;

import javafx.scene.paint.Color;

/**
 * Small helpers for JavaFX colors. JavaFX stores color channels as doubles from 0.0 to 1.0;
 * the game's palette is written as 0-255 integers, so these helpers convert between the two.
 */
public final class Colors {
    private Colors() {
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    /** An opaque color from 0-255 red, green and blue values. */
    public static Color rgb(int r, int g, int b) {
        return Color.rgb(clamp(r), clamp(g), clamp(b));
    }

    /** A color from 0-255 red, green, blue and alpha values. */
    public static Color rgb(int r, int g, int b, int a) {
        return Color.rgb(clamp(r), clamp(g), clamp(b), clamp(a) / 255.0);
    }

    public static int red(Color c) {
        return (int) Math.round(c.getRed() * 255);
    }

    public static int green(Color c) {
        return (int) Math.round(c.getGreen() * 255);
    }

    public static int blue(Color c) {
        return (int) Math.round(c.getBlue() * 255);
    }

    /** Mix a color with white: amount 0 keeps the color, 1 gives white. */
    public static Color mixWhite(Color c, double amount) {
        return c.interpolate(Color.WHITE, amount);
    }
}
