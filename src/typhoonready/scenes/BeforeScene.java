package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import typhoonready.ui.Colors;
import typhoonready.Config;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.models.InventoryException;
import typhoonready.models.Item;
import typhoonready.models.Task;
import typhoonready.ui.Art;
import typhoonready.ui.Button;
import typhoonready.ui.ConfirmModal;
import typhoonready.ui.Draw;
import typhoonready.ui.Hud;
import typhoonready.ui.InfoModal;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Rect;

/** Stage 1, BEFORE: shop with a limited budget, prep tasks with limited hours, and the go-bag. */
public class BeforeScene extends Scene {
    private static final int SHOP_COLS = 6;
    private static final int CARD_W = 126;
    private static final int CARD_H = 148;
    private static final int GAP = 8;
    private static final int SHOP_X = 24;
    private static final int SHOP_Y = 112;
    private static final Rect TASK_PANEL = new Rect(834, 80, 422, 506);
    private static final Rect GOBAG_PANEL = new Rect(24, 600, 1010, 108);

    /** What the mouse is over: kind is "item", "task" or "gobag". */
    public record Hit(String kind, String key) {
    }

    private final Map<String, Rect> itemRects = new LinkedHashMap<>();
    private final Map<String, Rect> taskRects = new LinkedHashMap<>();
    private Map<String, Rect> gobagRects = new LinkedHashMap<>();
    private Hit hover;
    private int mouseX;
    private int mouseY;

    public BeforeScene(Game game) {
        super(game);
        int i = 0;
        for (String itemId : state().getCatalog().keySet()) {
            int col = i % SHOP_COLS;
            int row = i / SHOP_COLS;
            itemRects.put(itemId, new Rect(SHOP_X + col * (CARD_W + GAP), SHOP_Y + row * (CARD_H + GAP), CARD_W, CARD_H));
            i++;
        }
        i = 0;
        for (String taskId : state().getTasks().keySet()) {
            taskRects.put(taskId, new Rect(TASK_PANEL.left() + 14, TASK_PANEL.top() + 50 + i * 41, TASK_PANEL.w - 28, 37));
            i++;
        }
        buttons.add(new Button(new Rect(GOBAG_PANEL.right() - 170, GOBAG_PANEL.top() + 12, 150, 36), "Pack all",
                this::packAll, Config.WOOD_DARK, Config.WHITE, 15, "solid", null, null));
        buttons.add(new Button(new Rect(1048, 600, 208, 108), "Ready na!", this::finish, Config.SAFE, Config.WHITE, 26,
                "solid", 18, null));
    }

    private static String peso(int amount) {
        return "₱" + String.format(Locale.US, "%,d", amount);
    }

    @Override
    public void onEnter() {
        GameState s = state();
        openModal(new InfoModal(
                s.getTyphoon().displayName() + " is coming!",
                List.of("PAGASA raised Signal No. " + s.getSignal().level() + " in your area ("
                                + s.getLocation().name() + ").",
                        "You have " + s.getSignal().prepHours() + " hours to prepare and a budget of "
                                + peso(s.getInventory().getBudget()) + ".",
                        "1) Buy supplies. Left-click to buy, right-click to return.",
                        "2) Choose prep tasks on the right. Each one takes hours.",
                        "3) Pack the go-bag below. It's all you can bring when you evacuate!",
                        "Tip: Items your family needs are marked with a star."),
                () -> { }, "Start", Config.STORM, 780, 440));
    }

    // -- getters and setters (used by the smoke test) -----------------------------------
    public void setHover(Hit hit, int x, int y) {
        hover = hit;
        mouseX = x;
        mouseY = y;
    }

    // -- actions ----------------------------------------------------------------------
    private void buy(String itemId) {
        try {
            Item item = state().getInventory().buy(itemId);
            toast("Bought: " + item.name() + "  (-₱" + item.price() + ")", Config.SAFE);
        } catch (InventoryException exc) {
            toast(exc.getMessage());
        }
    }

    private void refund(String itemId) {
        try {
            Item item = state().refundItem(itemId);
            toast("Returned: " + item.name() + "  (+₱" + item.price() + ")", Config.INFO);
        } catch (InventoryException exc) {
            toast(exc.getMessage());
        }
    }

    private void toggleTask(String taskId) {
        boolean done;
        try {
            done = state().toggleTask(taskId);
        } catch (GameState.TaskException exc) {
            toast(exc.getMessage());
            return;
        }
        if (done && taskId.equals("bulletin")) {
            showBulletin();
        }
    }

    private void showBulletin() {
        GameState s = state();
        String hazardLine;
        switch (s.getLocation().id()) {
            case "coastal":
                hazardLine = "Storm Surge Warning: the sea may rise 2–3 meters along the coast.";
                break;
            case "riverside":
                hazardLine = "Heavy rain expected; rivers may overflow and low-lying areas may flood.";
                break;
            default:
                hazardLine = "High chance of rain-induced landslides in mountainous areas.";
        }
        String peak = s.getTyphoon().rainfallAt(1.0).toUpperCase(Locale.ROOT);
        openModal(new InfoModal("PAGASA Tropical Cyclone Bulletin", List.of(
                s.getTyphoon().displayName() + ": " + s.getSignal().category() + ", winds of " + s.getSignal().windText() + ".",
                "TCWS #" + s.getSignal().level() + " in your area: " + s.getSignal().impact().toLowerCase(Locale.ROOT) + ".",
                "Highest expected rainfall warning: " + peak + ".",
                hazardLine,
                "Always get your information from OFFICIAL PAGASA and LGU channels."),
                () -> { }, "Noted!", Config.INFO, 780, 420));
    }

    public void packAll() {
        for (String itemId : state().getInventory().gobagCandidates()) {
            if (!state().getInventory().isPacked(itemId)) {
                state().getInventory().pack(itemId);
            }
        }
        toast("Packed every go-bag item.", Config.SAFE);
    }

    private void toggleGobag(String itemId) {
        try {
            boolean packed = state().getInventory().togglePack(itemId);
            toast((packed ? "Packed: " : "Removed: ") + state().getCatalog().get(itemId).name(),
                    packed ? Config.SAFE : Config.INFO);
        } catch (InventoryException exc) {
            toast(exc.getMessage());
        }
    }

    private void finish() {
        GameState s = state();
        List<String> warnings = new ArrayList<>();
        if (s.getInventory().gobagIds().isEmpty()) {
            warnings.add("Your go-bag is still empty.");
        }
        boolean doable = false;
        for (String t : s.getTasks().keySet()) {
            if (!s.getTasksDone().contains(t) && s.taskAvailable(t).ok()) {
                doable = true;
                break;
            }
        }
        if (doable) {
            warnings.add("You still have " + s.getHoursLeft() + " hours for other tasks.");
        }
        if (s.getInventory().moneyLeft() >= 150) {
            warnings.add("You still have " + peso(s.getInventory().moneyLeft()) + " left.");
        }
        if (!warnings.isEmpty()) {
            openModal(new ConfirmModal("Sigurado ka na? Are you sure?", String.join(" ", warnings), this::go, "Continue", "Go back"));
        } else {
            go();
        }
    }

    public void go() {
        game.goTo("before_events");
    }

    // -- input ------------------------------------------------------------------------
    @Override
    protected void onEvent(InputEvent event) {
        if (event.type == InputEvent.Type.MOUSE_MOTION) {
            mouseX = event.x;
            mouseY = event.y;
            hover = hit(event.x, event.y);
        } else if (event.isClick(InputEvent.LEFT) || event.isClick(InputEvent.RIGHT)) {
            Hit h = hit(event.x, event.y);
            if (h == null) {
                return;
            }
            boolean left = event.button == InputEvent.LEFT;
            if (h.kind().equals("item")) {
                if (left) {
                    buy(h.key());
                } else {
                    refund(h.key());
                }
            } else if (h.kind().equals("task") && left) {
                toggleTask(h.key());
            } else if (h.kind().equals("gobag") && left) {
                toggleGobag(h.key());
            }
        }
    }

    private Hit hit(int x, int y) {
        for (Map.Entry<String, Rect> e : itemRects.entrySet()) {
            if (e.getValue().contains(x, y)) {
                return new Hit("item", e.getKey());
            }
        }
        for (Map.Entry<String, Rect> e : taskRects.entrySet()) {
            if (e.getValue().contains(x, y)) {
                return new Hit("task", e.getKey());
            }
        }
        for (Map.Entry<String, Rect> e : gobagRects.entrySet()) {
            if (e.getValue().contains(x, y)) {
                return new Hit("gobag", e.getKey());
            }
        }
        return null;
    }

    // -- drawing ----------------------------------------------------------------------
    @Override
    protected void render(GraphicsContext g) {
        GameState s = state();
        Draw.fillRect(g, Config.PAPER, new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        Hud.topBar(g, s, "before", s.getLocation().name());
        Color hoursCol = s.getHoursLeft() > 2 ? Config.SUN : Config.DANGER;
        Color label = Colors.rgb(210, 222, 240);
        Draw.text(g, "Hours left", 470, 10, 13, label, true);
        Draw.text(g, s.getHoursLeft() + " / " + s.getSignal().prepHours() + " h", 470, 28, 24, hoursCol, true);
        Draw.text(g, "Budget", 640, 10, 13, label, true);
        Draw.text(g, peso(s.getInventory().moneyLeft()), 640, 28, 24, Config.SUN, true);
        Hud.stageDots(g, 1060, 24, "before");
        drawShop(g);
        drawTasks(g);
        drawGobag(g);
    }

    private void drawShop(GraphicsContext g) {
        GameState s = state();
        Map<String, Integer> needs = s.essentials();
        Draw.text(g, "Shop", 24, 76, 22, Config.INK, true);
        Rect r0 = Draw.text(g, "Left-click: buy  ·  Right-click: return  ·", 140, 82, 14, Config.MUTED);
        Draw.star(g, r0.right() + 12, r0.centerY(), 7, Config.PURPLE);
        Draw.text(g, "= your family needs it", r0.right() + 24, 82, 14, Config.MUTED);
        for (Map.Entry<String, Rect> e : itemRects.entrySet()) {
            String itemId = e.getKey();
            Item item = s.getCatalog().get(itemId);
            int count = s.getInventory().count(itemId);
            boolean hovered = hover != null && hover.equals(new Hit("item", itemId));
            boolean affordable = item.price() <= s.getInventory().moneyLeft();
            Color border = count > 0 ? Config.SAFE : (hovered ? Config.INFO : Config.LINE);
            Rect r = hovered ? e.getValue().move(0, -2) : e.getValue();
            Draw.card(g, r, Config.CARD, 14, border, 3, true);
            Art.blit(g, itemId, r.centerX(), r.top() + 8, 62, "midtop", affordable || count > 0 ? 255 : 110);
            Draw.text(g, item.name(), r.centerX(), r.top() + 78, 14, Config.INK, true, "midtop");
            Draw.text(g, "₱" + item.price(), r.centerX(), r.top() + 100, 15, affordable ? Config.INK : Config.DANGER, true,
                    "midtop");
            if (needs.containsKey(itemId)) {
                Draw.star(g, r.left() + 16, r.top() + 16, 8, Config.PURPLE);
                if (needs.get(itemId) > 1) {
                    Draw.text(g, count + "/" + needs.get(itemId), r.left() + 28, r.top() + 7, 14, Config.PURPLE, true);
                }
            }
            if (item.gobag()) {
                Draw.text(g, "go-bag", r.centerX(), r.bottom() - 24, 11, Config.WOOD_DARK, true, "midtop");
            }
            if (count > 0) {
                Draw.fillCircle(g, Config.SAFE, r.right() - 16, r.top() + 16, 14);
                Draw.text(g, "x" + count, r.right() - 16, r.top() + 16, 13, Config.WHITE, true, "center");
            }
        }
    }

    private void drawTasks(GraphicsContext g) {
        GameState s = state();
        Draw.card(g, TASK_PANEL, Config.CARD, 16, Config.LINE);
        Draw.text(g, "Prep tasks", TASK_PANEL.left() + 16, TASK_PANEL.top() + 12, 20, Config.INK, true);
        Draw.text(g, "click to do / undo", TASK_PANEL.right() - 16, TASK_PANEL.top() + 18, 13, Config.MUTED, false,
                "topright");
        for (Map.Entry<String, Rect> e : taskRects.entrySet()) {
            String taskId = e.getKey();
            Rect rect = e.getValue();
            Task task = s.getTasks().get(taskId);
            boolean done = s.getTasksDone().contains(taskId);
            boolean ok = s.taskAvailable(taskId).ok();
            boolean hovered = hover != null && hover.equals(new Hit("task", taskId));
            Color bg = done ? Colors.rgb(231, 248, 237) : (hovered ? Colors.rgb(240, 245, 255) : Config.PAPER);
            Draw.fillRect(g, bg, rect, 10);
            Rect box = new Rect(rect.left() + 8, rect.centerY() - 10, 20, 20);
            Draw.fillRect(g, done ? Config.SAFE : Config.WHITE, box, 5);
            Draw.strokeRect(g, done ? Config.SAFE : Config.MUTED, box, 2, 5);
            if (done) {
                Draw.lines(g, Config.WHITE, new double[][]{{box.left() + 4, box.centerY()},
                        {box.left() + 8, box.bottom() - 5}, {box.right() - 4, box.top() + 5}}, 3);
            }
            Color color = ok || done ? Config.INK : Config.MUTED;
            Draw.text(g, task.name(), rect.left() + 38, rect.top() + 8, 15, color, true);
            Draw.text(g, task.hours() + "h", rect.right() - 10, rect.top() + 9, 15, ok || done ? Config.INFO : Config.MUTED,
                    true, "topright");
            if (!ok && !done) {
                Draw.lock(g, rect.right() - 48, rect.centerY(), 12);
            }
        }
    }

    private void drawGobag(GraphicsContext g) {
        GameState s = state();
        Draw.fillRect(g, Config.GOBAG, GOBAG_PANEL, 16);
        Draw.text(g, "Go-Bag (3 days)", GOBAG_PANEL.left() + 18, GOBAG_PANEL.top() + 12, 18, Config.INK, true);
        Draw.text(g, "click an item to pack or remove it", GOBAG_PANEL.left() + 180, GOBAG_PANEL.top() + 16, 13,
                Config.WOOD_DARK);
        gobagRects = new LinkedHashMap<>();
        List<String> candidates = s.getInventory().gobagCandidates();
        if (candidates.isEmpty()) {
            Draw.text(g, "Buy items marked 'go-bag' first.", GOBAG_PANEL.left() + 18,
                    GOBAG_PANEL.top() + 56, 16, Config.WOOD_DARK);
        }
        for (int i = 0; i < candidates.size(); i++) {
            String itemId = candidates.get(i);
            Rect rect = new Rect(GOBAG_PANEL.left() + 18 + i * 60, GOBAG_PANEL.top() + 46, 52, 52);
            gobagRects.put(itemId, rect);
            boolean packed = s.getInventory().isPacked(itemId);
            if (packed) {
                Draw.fillRect(g, Config.WHITE, rect, 10);
            } else {
                Draw.strokeRect(g, Colors.rgb(201, 162, 79), rect, 2, 10);
            }
            Art.blit(g, itemId, rect.centerX(), rect.centerY(), 44, "center", packed ? 255 : 90);
            if (packed) {
                Draw.fillCircle(g, Config.SAFE, rect.right() - 4, rect.top() + 4, 8);
            } else {
                Draw.text(g, "+", rect.right() - 6, rect.top() + 6, 18, Config.WOOD_DARK, true, "center");
            }
        }
    }

    @Override
    protected void renderOverlay(GraphicsContext g) {
        if (hover == null || modal != null) {
            return;
        }
        GameState s = state();
        String title;
        String body;
        if (hover.kind().equals("item") || hover.kind().equals("gobag")) {
            Item item = s.getCatalog().get(hover.key());
            title = item.name();
            body = item.description();
            if (hover.kind().equals("item") && s.getInventory().count(hover.key()) > 0) {
                body += "  (You have " + s.getInventory().count(hover.key()) + ".)";
            }
        } else {
            Task task = s.getTasks().get(hover.key());
            GameState.TaskCheck check = s.taskAvailable(hover.key());
            title = task.name() + " (" + task.hours() + "h)";
            body = task.description() + (check.ok() ? "" : "  " + check.reason());
        }
        int width = 320;
        int height = Draw.paragraphHeight(body, width - 24, 15) + 44;
        int x = Math.min(mouseX + 16, Config.WIDTH - width - 8);
        int y = Math.min(mouseY + 16, Config.HEIGHT - height - 8);
        Rect box = new Rect(x, y, width, height);
        Draw.card(g, box, Config.INK, 12, null, 3, false);
        Draw.text(g, title, box.left() + 12, box.top() + 10, 15, Config.SUN, true);
        Draw.paragraph(g, body, new Rect(box.left() + 12, box.top() + 34, width - 24, height), 15, Config.WHITE);
    }
}
