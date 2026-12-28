package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import typhoonready.ui.Colors;
import typhoonready.Config;
import typhoonready.Game;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.Diorama;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** Title screen. */
public class TitleScene extends Scene {
    private final Diorama diorama;
    private double angle = 0.0;

    public TitleScene(Game game) {
        super(game);
        diorama = new Diorama(new Rect(0, 0, Config.WIDTH, Config.HEIGHT), "coastal", "storm", 0.45, 7L, 0.82);
        int cx = Config.WIDTH / 2;
        buttons.add(new Button(new Rect(cx - 130, 330, 260, 64), "Play", () -> game.goTo("setup"), Config.SUN,
                Config.INK, 26, "solid", null, KeyCode.ENTER));
        buttons.add(new Button(new Rect(cx - 130, 410, 260, 54), "How to play?", () -> game.goTo("howto"),
                Config.WHITE, Config.STORM, 20, "solid", null, null));
        buttons.add(new Button(new Rect(cx - 130, 480, 260, 50), "Quit", game::quit, Config.STORM, Config.WHITE,
                18, "solid", null, null));
    }

    @Override
    protected boolean allowMenu() {
        return false;
    }

    @Override
    protected void onEvent(InputEvent event) {
        if (event.isKey(KeyCode.ESCAPE)) {
            game.quit();
        }
    }

    @Override
    protected void tick(double dt) {
        angle += dt * 1.8;
        diorama.update(dt);
    }

    @Override
    protected void render(GraphicsContext g) {
        diorama.draw(g);
        Art.typhoonSymbol(g, 1050, 130, 70, angle, Colors.rgb(230, 238, 250));
        Draw.shade(g, Colors.rgb(15, 27, 51), 90, new Rect(0, 120, Config.WIDTH, 300));
        int[] offsets = {4, 0};
        for (int off : offsets) {
            Color color = off == 0 ? Config.WHITE : Config.STORM_DEEP;
            Rect r = Draw.text(g, "Typhoon", Config.WIDTH / 2 - 160 + off, 150 + off, 92, color, true, "midtop");
            Draw.text(g, "Ready", r.right() + 24 + off, 150 + off, 92, off == 0 ? Config.SUN : Config.STORM_DEEP, true,
                    "topleft");
        }
        Draw.text(g, "Handa ka na ba? Are you ready for the typhoon?", Config.WIDTH / 2, 270, 22,
                Config.WHITE, false, "midtop");
        Draw.text(g, "For Filipino families  ·  Based on PAGASA and NDRRMC guidelines", Config.WIDTH / 2,
                Config.HEIGHT - 28, 14, Config.WHITE, false, "center");
    }
}
