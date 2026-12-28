package typhoonready.scenes;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.List;

import typhoonready.Config;
import typhoonready.Game;
import typhoonready.data.Content;
import typhoonready.models.WindSignal;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.Draw;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** How-to-play pages. */
public class HowToScene extends Scene {
    private int page = 0;
    private final Button nextBtn;

    public HowToScene(Game game) {
        super(game);
        Button prevBtn = Button.outline(new Rect(60, 630, 180, 54), "Back", this::prev, Config.INFO, KeyCode.LEFT);
        nextBtn = new Button(new Rect(Config.WIDTH - 240, 630, 180, 54), "Next", this::next, Config.INFO,
                KeyCode.RIGHT);
        Button menuBtn = new Button(new Rect(Config.WIDTH / 2 - 90, 630, 180, 54), "Menu", () -> game.goTo("title"),
                Config.STORM);
        buttons.add(prevBtn);
        buttons.add(nextBtn);
        buttons.add(menuBtn);
    }

    @Override
    protected boolean allowMenu() {
        return false;
    }

    private void prev() {
        if (page == 0) {
            game.goTo("title");
        } else {
            page--;
        }
    }

    private void next() {
        if (page >= Content.HOWTO_PAGES.size() - 1) {
            game.goTo("setup");
        } else {
            page++;
        }
    }

    @Override
    protected void onEvent(InputEvent event) {
        if (event.isKey(KeyCode.ESCAPE)) {
            game.goTo("title");
        }
    }

    @Override
    protected void render(GraphicsContext g) {
        Draw.fillRect(g, Config.PAPER, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        Content.HowToPage howto = Content.HOWTO_PAGES.get(page);
        Draw.fillRect(g, Config.STORM, new Rect(0, 0, Config.WIDTH, 100));
        Draw.text(g, "How to play", 60, 18, 18, Config.SUN, true);
        Draw.text(g, howto.title(), 60, 42, 34, Config.WHITE, true);
        Draw.text(g, (page + 1) + " / " + Content.HOWTO_PAGES.size(), Config.WIDTH - 60, 50, 18, Config.WHITE, true,
                "midright");
        Rect box = new Rect(60, 130, Config.WIDTH - 120, 470);
        Draw.card(g, box, Config.CARD, 20);
        int y = box.top() + 30;
        for (String line : howto.lines()) {
            Draw.fillCircle(g, Config.INFO, box.left() + 40, y + 13, 7);
            y = Draw.paragraph(g, line, new Rect(box.left() + 64, y, box.w - 400, 200), 21) + 22;
        }
        pageArt(g, box);
        nextBtn.setText(page == Content.HOWTO_PAGES.size() - 1 ? "Start" : "Next");
    }

    private void pageArt(GraphicsContext g, Rect box) {
        int right = box.right() - 300;
        if (page == 0) {
            Art.blit(g, "house-coastal", right + 140, box.top() + 60, 260, "midtop");
            List<String> roles = List.of("nanay", "tatay", "lola", "dog");
            for (int i = 0; i < roles.size(); i++) {
                Art.blit(g, roles.get(i), right + 30 + i * 62, box.top() + 290, 60);
            }
        } else if (page == 1) {
            List<String> names = List.of("water", "food", "flashlight", "radio", "firstaid", "docs");
            for (int i = 0; i < names.size(); i++) {
                Art.blit(g, names.get(i), right + 30 + (i % 3) * 90, box.top() + 60 + (i / 3) * 100, 78);
            }
            Draw.text(g, "Go-Bag = 3 days of supplies", right + 140, box.top() + 300, 18, Config.WOOD_DARK, true,
                    "midtop");
        } else if (page == 2) {
            List<String> names = List.of("h-wire", "h-flood", "h-debris", "h-slide");
            for (int i = 0; i < names.size(); i++) {
                Art.blit(g, names.get(i), right + 40 + (i % 2) * 130, box.top() + 50 + (i / 2) * 140, 110);
            }
        } else {
            int i = 0;
            for (WindSignal sig : WindSignal.SIGNALS.values()) {
                Rect r = new Rect(right + 20, box.top() + 30 + i * 74, 260, 64);
                Draw.fillRect(g, sig.color(), r, 12);
                Draw.text(g, String.valueOf(sig.level()), r.left() + 30, r.centerY(), 36, Config.WHITE, true, "center");
                Draw.text(g, sig.category(), r.left() + 60, r.top() + 10, 16, Config.WHITE, true);
                Draw.text(g, sig.windText() + " · " + sig.leadHours() + " h", r.left() + 60, r.top() + 34, 14,
                        Config.WHITE);
                i++;
            }
        }
    }
}
