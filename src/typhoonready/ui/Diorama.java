package typhoonready.ui;

import java.util.Map;
import java.util.function.Consumer;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

import typhoonready.Config;

/** Paints the player's community (sky, ground, house, palm, flood, weather) into a rectangle. */
public class Diorama {
    private static final Map<String, Color[]> SKIES = Map.of(
            "clear", new Color[]{Colors.rgb(120, 196, 245), Colors.rgb(214, 238, 255)},
            "cloudy", new Color[]{Colors.rgb(96, 128, 168), Colors.rgb(176, 204, 228)},
            "storm", new Color[]{Config.STORM_DEEP, Config.STORM},
            "after", new Color[]{Colors.rgb(170, 208, 230), Colors.rgb(236, 246, 250)});

    private final Rect rect;
    private final String locationId;
    private final double houseX;
    private final Weather weather;
    private double waterLevel = 0.0;
    private double shownWater = 0.0;
    private double dark = 0.0;
    private Consumer<GraphicsContext> extraDraw;   // optional: drawn after the house (hazards)
    private String mood;
    private LinearGradient sky;

    public Diorama(Rect rect, String locationId, String mood, double intensity, Long seed, double houseX) {
        this.rect = rect;
        this.locationId = locationId;
        this.houseX = houseX;
        this.weather = new Weather(rect.w, rect.h, intensity, seed);
        setMood(mood);
    }

    public Diorama(Rect rect, String locationId, String mood, double intensity, Long seed) {
        this(rect, locationId, mood, intensity, seed, 0.58);
    }

    public void setMood(String mood) {
        this.mood = mood;
        Color[] c = SKIES.get(mood);
        this.sky = new LinearGradient(0, 0, 0, Math.max(1, rect.h - 1), false, CycleMethod.NO_CYCLE,
                new Stop(0, c[0]), new Stop(1, c[1]));
    }

    public void setIntensity(double value) {
        weather.setIntensity(Math.max(0.0, Math.min(1.0, value)));
    }

    public void setWaterLevel(double value) {
        waterLevel = value;
    }

    public void setDark(double value) {
        dark = value;
    }

    public void setExtraDraw(Consumer<GraphicsContext> extraDraw) {
        this.extraDraw = extraDraw;
    }

    public void update(double dt) {
        weather.update(dt);
        shownWater += (waterLevel - shownWater) * Math.min(1.0, dt * 1.5);
    }

    // -- painting --------------------------------------------------------------------
    private void ground(GraphicsContext s, int w, int h) {
        switch (locationId) {
            case "coastal":
                Draw.fillRect(s, Colors.rgb(232, 199, 122), 0, h - 120, w, 120, 0);
                Draw.fillRect(s, Config.SEA, 0, h - 70, w, 70, 0);
                for (int i = 0; i < w; i += 60) {
                    double off = Math.sin(weather.getTime() * 2 + i) * 4;
                    Draw.arc(s, Config.SKY_LIGHT, i, h - 78 + off, 60, 20, 0, 3.14, 3);
                }
                break;
            case "riverside":
                Draw.fillRect(s, Colors.rgb(150, 160, 170), 0, h - 120, w, 120, 0);
                Draw.fillRect(s, Colors.rgb(110, 120, 130), 0, h - 120, w, 8, 0);
                Draw.fillRect(s, Colors.rgb(98, 150, 190), 0, h - 50, w, 50, 0);
                break;
            default:
                Draw.fillRect(s, Config.GRASS, 0, h - 120, w, 120, 0);
                Draw.polygon(s, Colors.rgb(95, 160, 70), new double[][]{{0, h - 200}, {w * 0.35, h - 290},
                        {w * 0.7, h - 230}, {w, h - 300}, {w, h - 110}, {0, h - 110}});
        }
    }

    public void draw(GraphicsContext s) {
        int w = rect.w;
        int h = rect.h;
        s.save();
        s.translate(rect.x, rect.y);
        s.beginPath();
        s.rect(0, 0, w, h);
        s.closePath();
        s.clip();

        s.setFill(sky);
        s.fillRect(0, 0, w, h);
        Color cloud = mood.equals("storm") ? Colors.rgb(58, 78, 114) : Colors.rgb(240, 244, 250);
        if (mood.equals("after")) {
            Draw.fillCircle(s, Config.SUN, w - 90, 90, 46);
        }
        weather.drawClouds(s, cloud);
        ground(s, w, h);
        double intensity = weather.getIntensity();
        double sway = Math.sin(weather.getTime() * (1.5 + 3 * intensity)) * 14 * intensity;
        int houseW = Math.min(360, (int) (w * 0.6));
        Art.blit(s, "palm", (int) (w * 0.14), h - 80, 150, 0, "midbottom", -sway - 6 * intensity, 255);
        Art.blit(s, "house-" + locationId, (int) (w * houseX), h - 46, houseW, "midbottom");
        if (extraDraw != null) {
            extraDraw.accept(s);
        }
        if (shownWater > 0.01) {
            int wh = (int) (shownWater * h * 0.42);
            // Flood water: a rectangle with round "waves" cut out of its top edge (Shape.subtract).
            Shape water = new Rectangle(0, h - wh, w, wh + 20);
            for (int i = 0; i < w + 40; i += 40) {
                double off = Math.sin(weather.getTime() * 3 + i * 0.1) * 5;
                double cy = h - wh + (int) off - 8;
                water = Shape.subtract(water, new Circle(i, cy, 22));
            }
            s.setFill(Draw.withAlpha(Config.FLOOD_BROWN, 200));
            fillShape(s, water);
        }
        weather.draw(s);
        if (dark > 0) {
            Draw.shade(s, Colors.rgb(5, 10, 25), (int) (dark * 140), new Rect(0, 0, w, h));
        }
        s.restore();
    }

    /** Fill a JavaFX geometry Shape (the result of Shape.subtract is a Path) on the canvas. */
    private static void fillShape(GraphicsContext g, Shape shape) {
        if (!(shape instanceof Path path)) {
            return;
        }
        g.setFillRule(path.getFillRule());
        g.beginPath();
        for (PathElement el : path.getElements()) {
            if (el instanceof MoveTo m) {
                g.moveTo(m.getX(), m.getY());
            } else if (el instanceof LineTo l) {
                g.lineTo(l.getX(), l.getY());
            } else if (el instanceof QuadCurveTo q) {
                g.quadraticCurveTo(q.getControlX(), q.getControlY(), q.getX(), q.getY());
            } else if (el instanceof CubicCurveTo c) {
                g.bezierCurveTo(c.getControlX1(), c.getControlY1(), c.getControlX2(), c.getControlY2(), c.getX(), c.getY());
            } else if (el instanceof ClosePath) {
                g.closePath();
            }
        }
        g.fill();
    }
}
