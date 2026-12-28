package typhoonready.scenes;

import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import typhoonready.Config;
import typhoonready.ui.Colors;
import typhoonready.Game;
import typhoonready.GameState;
import typhoonready.GameState.StatDelta;
import typhoonready.models.Choice;
import typhoonready.models.Event;
import typhoonready.ui.Button;
import typhoonready.ui.Diorama;
import typhoonready.ui.Draw;
import typhoonready.ui.FeedbackModal;
import typhoonready.ui.Hud;
import typhoonready.ui.InfoModal;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Modal;
import typhoonready.ui.RankFeedbackModal;
import typhoonready.ui.Rect;

/**
 * EventStageScene: the shared decision-card engine used by every stage.
 *
 * Subclasses (BeforeEventsScene, DuringScene, AfterEventsScene) override the stage name,
 * mood, visuals, and what happens when the stage ends.
 */
public abstract class EventStageScene extends Scene {
    private static final Map<String, Color> KIND_COLORS = Map.of(
            "info", Config.INFO, "alert", Config.WARN, "danger", Config.DANGER, "calm", Config.SAFE,
            "rank", Config.PURPLE);
    private static final int RANK_ROW_H = 58;
    private static final int RANK_GAP = 8;
    protected static final Rect CARD_RECT = new Rect(652, 78, 612, 630);
    protected static final Rect SCENE_RECT = new Rect(0, 64, 640, Config.HEIGHT - 64);

    protected final Diorama diorama;
    protected final Set<String> seen = new HashSet<>();
    protected final Set<String> allowed;
    protected Event event;
    protected String body = "";
    protected List<StatDelta> variantDeltas = new ArrayList<>();
    protected List<ChoiceCard> cards = new ArrayList<>();
    protected int count = 0;
    protected boolean finished = false;
    // Ranking questions: the player's current order (indexes into event.getRankItems()), and drag state.
    protected List<Integer> rankOrder = new ArrayList<>();
    private int rankTop = 0;
    private int dragPos = -1;          // position being dragged, or -1
    private int dragOffset = 0;        // mouse y minus the row's top when the drag started
    private int dragY = 0;             // current top of the dragged row
    private int hoverPos = -1;
    private Button submitBtn;

    protected EventStageScene(Game game) {
        super(game);
        diorama = new Diorama(SCENE_RECT, state().getLocation().id(), mood(), baseIntensity(), 3L);
        diorama.setWaterLevel(state().getWaterLevel());
        allowed = plan();
    }

    // -- hooks for subclasses -----------------------------------------------------------
    public abstract String stage();

    protected abstract String mood();

    protected int maxEvents() {
        return 99;
    }

    protected double baseIntensity() {
        return 0.0;
    }

    /** The ids allowed in this stage, or null for every applicable event. */
    protected Set<String> plan() {
        return null;
    }

    /** Return a Modal to show before the first event, or null. */
    protected Modal intro() {
        return null;
    }

    protected void onNewEvent(Event e) {
    }

    protected void onChoice(Event e, Choice choice) {
    }

    protected abstract void finish();

    protected String headerExtra() {
        return "";
    }

    // -- getters (used by the smoke test) ------------------------------------------------
    public Event getEvent() {
        return event;
    }

    public List<ChoiceCard> getCards() {
        return cards;
    }

    public int getCount() {
        return count;
    }

    // -- flow -------------------------------------------------------------------------
    @Override
    public void onEnter() {
        Modal m = intro();
        if (m != null) {
            openModal(m);
        }
        advance();
    }

    protected int remaining() {
        return state().getLibrary().remainingEstimate(stage(), state(), seen, allowed);
    }

    protected void advance() {
        String reason = state().gameOverReason();
        if (reason != null) {
            openModal(new InfoModal("Game over", List.of(reason, "Let's look at what you learned."),
                    () -> game.goTo("evaluation"), "See evaluation", Config.DANGER, 700, 340));
            return;
        }
        Event next = null;
        if (count < maxEvents()) {
            next = state().getLibrary().nextEvent(stage(), state(), seen, allowed);
        }
        if (next == null) {
            event = null;
            if (!finished) {
                finished = true;
                finish();
            }
            return;
        }
        seen.add(next.getId());
        count++;
        event = next;
        variantDeltas = state().showEvent(next);
        body = next.renderBody(state());
        onNewEvent(next);
        layoutChoices();
    }

    private void layoutChoices() {
        int width = CARD_RECT.w - 48;
        int top = CARD_RECT.top() + 78 + Draw.paragraphHeight(body, width, 19) + (variantDeltas.isEmpty() ? 0 : 28) + 44;
        cards = new ArrayList<>();
        buttons.remove(submitBtn);
        submitBtn = null;
        rankOrder = new ArrayList<>();
        dragPos = -1;
        if (event.isRanking()) {
            layoutRanking(top);
            return;
        }
        // Shuffle the display order so the correct answer isn't always A.
        // The event data keeps its own order; only the cards on screen are mixed.
        List<Choice> choices = new ArrayList<>(event.getChoices());
        java.util.Collections.shuffle(choices, state().getRng());
        for (int i = 0; i < choices.size(); i++) {
            Choice.Availability a = choices.get(i).availability(state());
            int h = ChoiceCard.heightFor(choices.get(i).getText(), width) + (a.available() ? 0 : 18);
            cards.add(new ChoiceCard(new Rect(CARD_RECT.left() + 24, top, width, h), i, choices.get(i), a.available(),
                    a.reason()));
            top += h + 10;
        }
    }

    // -- ranking questions ----------------------------------------------------------------
    private void layoutRanking(int top) {
        int n = event.getRankItems().size();
        for (int i = 0; i < n; i++) {
            rankOrder.add(i);
        }
        // Shuffle until the starting order is clearly not the answer.
        for (int tries = 0; tries < 20 && event.rankAccuracy(rankOrder) > 0.5; tries++) {
            java.util.Collections.shuffle(rankOrder, state().getRng());
        }
        rankTop = top + 18;
        submitBtn = new Button(new Rect(CARD_RECT.centerX() - 130, CARD_RECT.bottom() - 66, 260, 50), "Lock in my order",
                this::submitRanking, Config.PURPLE, KeyCode.ENTER);
        buttons.add(submitBtn);
    }

    /** The rectangle of a row at a position in the list. */
    private Rect rankRow(int pos) {
        return new Rect(CARD_RECT.left() + 24, rankTop + pos * (RANK_ROW_H + RANK_GAP), CARD_RECT.w - 48, RANK_ROW_H);
    }

    private int rankPosAt(int x, int y) {
        for (int pos = 0; pos < rankOrder.size(); pos++) {
            if (rankRow(pos).contains(x, y)) {
                return pos;
            }
        }
        return -1;
    }

    /** Move the item at position from to position to (used by dragging, arrow buttons, and tests). */
    public void moveRank(int from, int to) {
        if (from < 0 || from >= rankOrder.size()) {
            return;
        }
        to = Math.max(0, Math.min(rankOrder.size() - 1, to));
        Integer item = rankOrder.remove(from);
        rankOrder.add(to, item);
    }

    public List<Integer> getRankOrder() {
        return rankOrder;
    }

    /** Replace the whole order (used by the smoke test). */
    public void setRankOrder(List<Integer> order) {
        rankOrder = new ArrayList<>(order);
    }

    public void submitRanking() {
        if (event == null || !event.isRanking() || modal != null) {
            return;
        }
        Event e = event;
        GameState.RankOutcome outcome = state().chooseRanking(stage(), e, rankOrder);
        buttons.remove(submitBtn);
        submitBtn = null;
        dragPos = -1;
        openModal(new RankFeedbackModal(e, outcome, this::advance));
    }

    private boolean rankEvent(InputEvent e) {
        if (event == null || !event.isRanking()) {
            return false;
        }
        if (e.type == InputEvent.Type.MOUSE_MOTION) {
            if (dragPos >= 0) {
                int minY = rankRow(0).top();
                int maxY = rankRow(rankOrder.size() - 1).top();
                dragY = Math.max(minY - 10, Math.min(maxY + 10, e.y - dragOffset));
            }
            hoverPos = rankPosAt(e.x, e.y);
        } else if (e.isClick(InputEvent.LEFT)) {
            int pos = rankPosAt(e.x, e.y);
            if (pos >= 0) {
                Rect r = rankRow(pos);
                // the small arrows on the right move one step without dragging
                if (e.x >= r.right() - 44) {
                    moveRank(pos, e.y < r.centerY() ? pos - 1 : pos + 1);
                    return true;
                }
                dragPos = pos;
                dragOffset = e.y - r.top();
                dragY = r.top();
            }
        } else if (e.isRelease(InputEvent.LEFT) && dragPos >= 0) {
            int target = (int) Math.round((dragY - rankTop) / (double) (RANK_ROW_H + RANK_GAP));
            moveRank(dragPos, target);
            dragPos = -1;
        }
        return true;
    }

    private void drawRanking(GraphicsContext g, int y) {
        Draw.text(g, "Drag to reorder (or use the arrows), then lock in.", CARD_RECT.left() + 24, y + 2, 15, Config.MUTED,
                true);
        Rect first = rankRow(0);
        Rect last = rankRow(rankOrder.size() - 1);
        Draw.text(g, "TOP PRIORITY", first.right(), first.top() - 18, 12, Config.PURPLE, true, "topright");
        Draw.text(g, "LOWEST PRIORITY", last.right(), last.bottom() + 4, 12, Config.MUTED, true, "topright");
        // Where the dragged row would land, so the others make room for it.
        int target = dragPos < 0 ? -1
                : Math.max(0, Math.min(rankOrder.size() - 1,
                        (int) Math.round((dragY - rankTop) / (double) (RANK_ROW_H + RANK_GAP))));
        List<Integer> shown = new ArrayList<>(rankOrder);
        if (dragPos >= 0) {
            Integer item = shown.remove(dragPos);
            shown.add(target, item);
        }
        for (int pos = 0; pos < shown.size(); pos++) {
            int item = shown.get(pos);
            if (dragPos >= 0 && pos == target) {
                Rect slot = rankRow(pos);
                Draw.strokeRect(g, Config.PURPLE, slot, 2, 12);
                continue;
            }
            drawRankRow(g, rankRow(pos), pos, item, dragPos < 0 && pos == hoverPos, false);
        }
        if (dragPos >= 0) {
            Rect r = rankRow(0).withY(dragY);
            drawRankRow(g, r, target, rankOrder.get(dragPos), true, true);
        }
    }

    private void drawRankRow(GraphicsContext g, Rect r, int pos, int item, boolean hover, boolean dragging) {
        if (dragging) {
            Draw.fillRect(g, Draw.withAlpha(Config.BLACK, 40), r.move(4, 6), 12);
        }
        Draw.fillRect(g, dragging ? Colors.rgb(245, 238, 255) : Config.CARD, r, 12);
        Draw.strokeRect(g, hover || dragging ? Config.PURPLE : Config.LINE, r, 3, 12);
        Draw.fillCircle(g, Config.PURPLE, r.left() + 28, r.centerY(), 16);
        Draw.text(g, String.valueOf(pos + 1), r.left() + 28, r.centerY(), 17, Config.WHITE, true, "center");
        // grip dots
        for (int k = 0; k < 3; k++) {
            Draw.fillCircle(g, Config.MUTED, r.left() + 56, r.centerY() - 8 + k * 8, 2);
            Draw.fillCircle(g, Config.MUTED, r.left() + 62, r.centerY() - 8 + k * 8, 2);
        }
        String text = event.getRankItems().get(item).text();
        int th = Draw.paragraphHeight(text, r.w - 130, 16);
        Draw.paragraph(g, text, new Rect(r.left() + 76, r.centerY() - th / 2, r.w - 130, r.h), 16, Config.INK);
        int ax = r.right() - 24;
        Draw.polygon(g, Config.MUTED, new double[][]{{ax - 8, r.top() + 22}, {ax + 8, r.top() + 22}, {ax, r.top() + 12}});
        Draw.polygon(g, Config.MUTED,
                new double[][]{{ax - 8, r.bottom() - 22}, {ax + 8, r.bottom() - 22}, {ax, r.bottom() - 12}});
    }

    public void pick(int index) {
        if (event == null || index >= cards.size()) {
            return;
        }
        ChoiceCard card = cards.get(index);
        if (!card.isAvailable()) {
            toast(card.getReason());
            return;
        }
        Event e = event;
        Choice choice = card.getChoice();
        GameState.Outcome outcome = state().choose(stage(), e, choice);
        onChoice(e, choice);
        diorama.setWaterLevel(state().getWaterLevel());
        openModal(new FeedbackModal(outcome.quality(), outcome.feedback(), outcome.tip(), outcome.deltas(), this::advance));
    }

    // -- input ------------------------------------------------------------------------
    @Override
    protected void onEvent(InputEvent e) {
        if (rankEvent(e)) {
            return;
        }
        if (e.type == InputEvent.Type.MOUSE_MOTION) {
            for (ChoiceCard c : cards) {
                c.setHover(c.getRect().contains(e.x, e.y));
            }
        } else if (e.isClick(InputEvent.LEFT)) {
            for (ChoiceCard c : cards) {
                if (c.getRect().contains(e.x, e.y)) {
                    pick(c.getIndex());
                    return;
                }
            }
        } else if (e.type == InputEvent.Type.KEY_DOWN) {
            KeyCode[] numbers = {KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4};
            KeyCode[] letters = {KeyCode.A, KeyCode.B, KeyCode.C, KeyCode.D};
            for (int i = 0; i < numbers.length; i++) {
                if (e.key == numbers[i] || e.key == letters[i]) {
                    pick(i);
                    return;
                }
            }
        }
    }

    @Override
    protected void tick(double dt) {
        diorama.update(dt);
    }

    // -- drawing ----------------------------------------------------------------------
    @Override
    protected void render(GraphicsContext g) {
        Draw.fillRect(g, stage().equals("during") ? Config.STORM_DEEP : Config.PAPER,
                new Rect(0, 0, Config.WIDTH, Config.HEIGHT));
        diorama.draw(g);
        Hud.topBar(g, state(), stage(), headerExtra());
        Hud.stats(g, state(), 470);
        Hud.family(g, state(), 12, Config.HEIGHT - 124);
        renderSceneExtras(g);
        if (event == null) {
            return;
        }
        Color color = KIND_COLORS.getOrDefault(event.getKind(), Config.INFO);
        Draw.card(g, CARD_RECT, Config.PAPER, 20, null, 3, false);
        Draw.fillCorners(g, color, new Rect(CARD_RECT.left(), CARD_RECT.top(), CARD_RECT.w, 60), 20, 20, 0, 0);
        Draw.text(g, event.renderTitle(state()), CARD_RECT.left() + 24, CARD_RECT.top() + 14, 25, Config.WHITE, true);
        int total = Math.min(maxEvents(), count + remaining());
        Draw.text(g, count + " / " + total, CARD_RECT.right() - 20, CARD_RECT.top() + 20, 16,
                color.equals(Config.WARN) ? Draw.darken(color, 0.55) : Config.WHITE, true, "topright");
        int width = CARD_RECT.w - 48;
        int y = Draw.paragraph(g, body, new Rect(CARD_RECT.left() + 24, CARD_RECT.top() + 76, width, 300), 19);
        if (!variantDeltas.isEmpty()) {
            List<String> parts = new ArrayList<>();
            boolean anyNegative = false;
            for (StatDelta d : variantDeltas) {
                parts.add((d.amount() > 0 ? "+" : "") + d.amount() + " " + d.label());
                anyNegative |= d.amount() < 0;
            }
            Draw.text(g, "Effect of your preparation:  " + String.join("   ", parts), CARD_RECT.left() + 24, y + 2, 14,
                    anyNegative ? Config.DANGER : Config.SAFE, true);
            y += 28;
        }
        if (event.isRanking()) {
            drawRanking(g, y + 12);
            return;
        }
        Draw.text(g, "What will you do?  (1–4 or click)", CARD_RECT.left() + 24, y + 12, 15, Config.MUTED, true);
        for (ChoiceCard c : cards) {
            c.draw(g);
        }
    }

    protected void renderSceneExtras(GraphicsContext g) {
    }
}
