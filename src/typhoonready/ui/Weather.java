package typhoonready.ui;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import java.util.Random;

/** Particle-based weather (rain, wind streaks, flying debris, clouds, lightning) in a w x h box. */
public class Weather {
    private static final Color[] DEBRIS_COLORS = {Colors.rgb(127, 142, 163), Colors.rgb(61, 160, 90),
            Colors.rgb(201, 138, 75)};

    private final int w;
    private final int h;
    private final Random rng;
    private double intensity;
    private double time = 0.0;
    private double flash = 0.0;
    private double nextFlash = 3.0;
    private final double[][] drops = new double[320][];    // x, y, speed, length
    private final double[][] streaks = new double[26][];   // x, y, speed, length
    private final double[][] debris = new double[8][];     // x, y, speed, angle, color index
    private final double[][] clouds = new double[6][];     // x, y, radius, speed

    public Weather(int w, int h, double intensity, Long seed) {
        this.w = w;
        this.h = h;
        this.rng = seed == null ? new Random() : new Random(seed);
        this.intensity = intensity;
        for (int i = 0; i < drops.length; i++) {
            drops[i] = drop(true);
        }
        for (int i = 0; i < streaks.length; i++) {
            streaks[i] = streak();
        }
        for (int i = 0; i < debris.length; i++) {
            debris[i] = debrisPiece();
        }
        for (int i = 0; i < clouds.length; i++) {
            clouds[i] = new double[]{uniform(-100, w), uniform(10, 120), uniform(90, 200), uniform(8, 20)};
        }
    }

    private double uniform(double a, double b) {
        return a + (b - a) * rng.nextDouble();
    }

    private double[] drop(boolean randomY) {
        return new double[]{uniform(-200, w), randomY ? uniform(-h, h) : -20, uniform(600, 900), uniform(10, 22)};
    }

    private double[] streak() {
        return new double[]{uniform(-w, 0), uniform(0, h), uniform(500, 900), uniform(30, 90)};
    }

    private double[] debrisPiece() {
        return new double[]{uniform(-w, 0), uniform(40, h * 0.7), uniform(300, 600), uniform(0, 6.28),
                rng.nextInt(DEBRIS_COLORS.length)};
    }

    public double getIntensity() {
        return intensity;
    }

    public void setIntensity(double value) {
        intensity = value;
    }

    public double getTime() {
        return time;
    }

    public double wind() {
        return 80 + 520 * intensity;
    }

    public void update(double dt) {
        time += dt;
        int active = (int) (drops.length * intensity);
        for (int i = 0; i < active; i++) {
            double[] d = drops[i];
            d[1] += d[2] * dt;
            d[0] += wind() * 0.35 * dt;
            if (d[1] > h || d[0] > w + 40) {
                drops[i] = drop(false);
            }
        }
        for (int i = 0; i < streaks.length; i++) {
            double[] s = streaks[i];
            s[0] += s[2] * dt * (0.4 + intensity);
            if (s[0] > w + 100) {
                streaks[i] = streak();
            }
        }
        for (int i = 0; i < debris.length; i++) {
            double[] b = debris[i];
            b[0] += b[2] * dt;
            b[1] += Math.sin(time * 3 + b[3]) * 40 * dt;
            b[3] += dt * 6;
            if (b[0] > w + 40) {
                debris[i] = debrisPiece();
            }
        }
        for (double[] c : clouds) {
            c[0] += c[3] * (1 + 3 * intensity) * dt;
            if (c[0] - c[2] > w) {
                c[0] = -c[2] * 2;
            }
        }
        if (intensity > 0.6) {
            nextFlash -= dt;
            if (nextFlash <= 0) {
                flash = 1.0;
                nextFlash = uniform(2.5, 7.0) / intensity;
            }
        }
        flash = Math.max(0.0, flash - dt * 3);
    }

    public void drawClouds(GraphicsContext g, Color color) {
        for (double[] c : clouds) {
            double x = c[0];
            double y = c[1];
            double r = c[2];
            Draw.fillEllipse(g, color, x - r, y - r * 0.3, r * 2, r * 0.6);
            Draw.fillEllipse(g, color, x - r * 0.5, y - r * 0.5, r * 1.1, r * 0.6);
        }
    }

    public void draw(GraphicsContext g) {
        if (intensity <= 0.02) {
            return;
        }
        int active = (int) (drops.length * intensity);
        double slant = wind() * 0.02;
        Color rain = Colors.rgb(200, 226, 255);
        for (int i = 0; i < active; i++) {
            double[] d = drops[i];
            Draw.line(g, rain, d[0], d[1], d[0] + slant, d[1] + d[3], 2);
        }
        if (intensity > 0.35) {
            int n = (int) (streaks.length * (intensity - 0.3));
            Color streakColor = Colors.rgb(230, 240, 255);
            for (int i = 0; i < n; i++) {
                double[] s = streaks[i];
                Draw.line(g, streakColor, s[0], s[1], s[0] + s[3], s[1] - 4, 2);
            }
        }
        if (intensity > 0.65) {
            int n = (int) (debris.length * (intensity - 0.5) * 2);
            for (int i = 0; i < Math.min(n, debris.length); i++) {
                double[] b = debris[i];
                double[][] p = new double[4][];
                for (int k = 0; k < 4; k++) {
                    p[k] = new double[]{b[0] + Math.cos(b[3] + k * 1.57) * 9, b[1] + Math.sin(b[3] + k * 1.57) * 4};
                }
                Draw.polygon(g, DEBRIS_COLORS[(int) b[4]], p);
            }
        }
        if (flash > 0) {
            Draw.shade(g, Colors.rgb(255, 255, 240), (int) (flash * 120), new Rect(0, 0, w, h));
        }
    }
}
