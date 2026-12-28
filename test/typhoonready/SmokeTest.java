package typhoonready;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

import javafx.application.Platform;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;

import typhoonready.models.InventoryException;
import typhoonready.models.ScoreCard;
import typhoonready.scenes.BeforeScene;
import typhoonready.scenes.ChoiceCard;
import typhoonready.scenes.EvaluationScene;
import typhoonready.scenes.EventStageScene;
import typhoonready.scenes.HazardHuntScene;
import typhoonready.scenes.ResultsScene;
import typhoonready.scenes.Scene;
import typhoonready.scenes.SetupScene;
import typhoonready.ui.InputEvent;
import typhoonready.ui.Modal;

/**
 * Smoke test for Typhoon Ready (JavaFX version). No window is opened: the game draws on its
 * off-screen Canvas, and screenshots are taken with Canvas.snapshot().
 *
 * Plays complete games (Before -> During -> hazard hunt -> After -> Results -> Lessons) for every
 * location and every wind signal, once with a "smart" strategy (best choices, essentials bought)
 * and three times with random choices. It fails if any game crashes, gets stuck, offers an event
 * with no available choice, or if smart play does not survive with a high score.
 *
 * Run:  test.bat [shots]   (the JavaFX toolkit is started, but no window is shown)
 */
public class SmokeTest {
    static File shotDir = null;

    record Result(String strategy, String loc, int lvl, int total, String grade, boolean survived, int decisions) {
    }

    static void frame(Game game, InputEvent... events) {
        game.step(List.of(events), 1 / 30.0);
    }

    static void closeModals(Game game, int limit) {
        for (int i = 0; i < limit; i++) {
            Modal m = game.getScene().getModal();
            if (m == null) {
                return;
            }
            for (int j = 0; j < 12; j++) {
                m.update(0.1);
            }
            m.getButtons().get(0).click();   // first button = continue / yes
            if (game.getScene().getModal() == m) {
                game.getScene().setModal(null);
            }
            frame(game);
        }
    }

    static void shot(Game game, boolean shots, String name) {
        if (shots && shotDir != null) {
            try {
                writePng(game.getScreen().snapshot(null, null), new File(shotDir, name + ".png"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    static Result play(String location, int level, Random rng, String strategy, boolean shots) {
        Game game = new Game();
        frame(game);
        shot(game, shots, location + "_" + level + "_0_title");
        game.goTo("setup");
        frame(game);
        shot(game, shots, location + "_" + level + "_0_setup");
        SetupScene setup = (SetupScene) game.getScene();
        setup.setLocationId(location);
        setup.setSignalLevel(level);
        setup.start();
        frame(game);
        if (!(game.getScene() instanceof BeforeScene)) {
            throw new AssertionError(game.getScene().getClass());
        }
        String p = (strategy.equals("smart") ? "" : "random_") + location + "_" + level + "_";
        shot(game, shots, p + "0_before_intro");
        closeModals(game, 20);
        GameState s = game.getState();
        List<Object[]> targets = new ArrayList<>();
        List<String> ids = new ArrayList<>(s.getCatalog().keySet());
        if (strategy.equals("smart")) {
            for (Map.Entry<String, Integer> e : s.essentials().entrySet()) {
                targets.add(new Object[]{e.getKey(), e.getValue()});
            }
        } else {
            for (int i = 0; i < 12; i++) {
                targets.add(new Object[]{ids.get(rng.nextInt(ids.size())), 1});
            }
        }
        for (Object[] t : targets) {
            for (int q = 0; q < (int) t[1]; q++) {
                try {
                    s.getInventory().buy((String) t[0]);
                } catch (InventoryException ignored) {
                    // not enough money: fine
                }
            }
        }
        for (String extra : List.of("rope", "plywood", "powerbank")) {
            try {
                s.getInventory().buy(extra);
            } catch (InventoryException ignored) {
                // not enough money: fine
            }
        }
        // invalid operations must throw an InventoryException
        List<Runnable> bad = List.of(
                () -> s.getInventory().buy("nope"),
                () -> s.getInventory().refund(ids.stream().filter(i -> !s.getInventory().has(i)).findFirst().get()),
                () -> s.getInventory().pack("rope"));
        for (Runnable r : bad) {
            try {
                r.run();
                throw new AssertionError("expected an InventoryException");
            } catch (InventoryException expected) {
                // good
            }
        }
        for (String tid : s.getLocation().relevantTasks()) {
            try {
                s.toggleTask(tid);
            } catch (GameState.TaskException ignored) {
                // not enough time or missing item
            }
        }
        BeforeScene before = (BeforeScene) game.getScene();
        if (strategy.equals("smart")) {
            before.packAll();
        }
        before.setHover(new BeforeScene.Hit("item", "water"), 300, 300);
        frame(game);
        before.setHover(new BeforeScene.Hit("task", "tie_roof"), 300, 300);
        frame(game);
        shot(game, shots, p + "1_before");
        before.go();
        frame(game);

        List<String> seenScenes = new ArrayList<>();
        boolean done = false;
        for (int step = 0; step < 200; step++) {
            Scene scene = game.getScene();
            seenScenes.add(scene.getClass().getSimpleName());
            if (scene instanceof EvaluationScene ev) {
                for (int j = 0; j < 40; j++) {
                    frame(game);
                }
                if (ev.getPercent() < 0 || ev.getPercent() > 100) {
                    throw new AssertionError("evaluation out of range: " + ev.getPercent());
                }
                shot(game, shots, p + "8_evaluation");
                ev.getButtons().get(0).click();
                frame(game);
                continue;
            }
            if (scene instanceof ResultsScene) {
                shot(game, shots, p + "9_results");
                done = true;
                break;
            }
            if (scene instanceof EventStageScene esc && esc.getModal() != null && esc.getCount() == 1
                    && esc.getEvent() != null) {
                shot(game, shots, p + "2_" + esc.stage() + "_intro");
            }
            closeModals(game, 20);
            scene = game.getScene();
            if (scene instanceof EventStageScene es && es.getEvent() != null && es.getEvent().isRanking()) {
                frame(game);
                int n = es.getEvent().getRankItems().size();
                if (es.getRankOrder().size() != n) {
                    throw new AssertionError("ranking not laid out: " + es.getEvent().getId());
                }
                shot(game, shots, p + "7_rank_" + es.getEvent().getId());
                // exercise the drag code: drag the first row down two places
                es.moveRank(0, 2);
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    order.add(i);
                }
                if (!strategy.equals("smart")) {
                    java.util.Collections.shuffle(order, rng);
                }
                es.setRankOrder(order);
                es.submitRanking();
                frame(game);
                if (es.getModal() != null) {
                    for (int j = 0; j < 12; j++) {
                        es.getModal().update(0.1);
                    }
                    frame(game);
                    shot(game, shots, p + "7_rank_" + es.getEvent().getId() + "_feedback");
                }
                closeModals(game, 2);
            } else if (scene instanceof EventStageScene es && es.getEvent() != null) {
                frame(game);
                if (es.getCount() == 1) {
                    shot(game, shots, p + "2_" + es.stage());
                }
                List<ChoiceCard> avail = new ArrayList<>();
                for (ChoiceCard c : es.getCards()) {
                    if (c.isAvailable()) {
                        avail.add(c);
                    }
                }
                if (avail.isEmpty()) {
                    throw new AssertionError("No available choice in " + es.getEvent().getId());
                }
                ChoiceCard pick;
                if (strategy.equals("smart")) {
                    pick = avail.stream().filter(c -> c.getChoice().getQuality().equals("good")).findFirst()
                            .orElse(avail.get(0));
                } else {
                    pick = avail.get(rng.nextInt(avail.size()));
                }
                es.pick(pick.getIndex());
                frame(game);
                if (es.getCount() == 1 && es.getModal() != null) {
                    for (int j = 0; j < 12; j++) {
                        es.getModal().update(0.1);
                    }
                    frame(game);
                    shot(game, shots, p + "3_" + es.stage() + "_feedback");
                }
                if (shots && es.stage().equals("during") && es.getCount() == 5) {
                    closeModals(game, 1);
                    shot(game, shots, p + "4_during_mid");
                }
            } else if (scene instanceof HazardHuntScene hh) {
                List<String> spots = hh.getSpots();
                List<String> hazards = hh.getHazards();
                // open the inspect dialog the real way (a click) once, for the screenshot
                String first = spots.get(0);
                int[] c0 = hh.hazardCenter(first);
                frame(game, InputEvent.mouseDown(InputEvent.LEFT, c0[0], c0[1] + 64));
                if (hh.getModal() == null) {
                    throw new AssertionError("clicking a spot should open the inspect dialog");
                }
                shot(game, shots, p + "5_hazard");
                hh.setModal(null);
                for (String id : spots) {
                    boolean truth = hazards.contains(id);
                    if (strategy.equals("smart")) {
                        hh.judge(id, truth);
                    } else if (rng.nextInt(4) > 0) {
                        hh.judge(id, rng.nextBoolean());
                    }
                    if (!hh.isRevealed()) {
                        closeModals(game, 1);
                    }
                }
                if (!hh.isRevealed()) {
                    hh.end();
                }
                frame(game);
                shot(game, shots, p + "6_hazard_end");
                if (shots && game.getScene() == hh && hh.getModal() != null) {
                    Modal results = hh.getModal();
                    hh.setModal(null);
                    frame(game);
                    shot(game, shots, p + "6_hazard_marks");
                    hh.setModal(results);
                }
                closeModals(game, 2);
            } else {
                frame(game);
            }
        }
        if (!done) {
            throw new AssertionError("Game did not finish: " + seenScenes.subList(Math.max(0, seenScenes.size() - 5),
                    seenScenes.size()));
        }
        ScoreCard card = ((ResultsScene) game.getScene()).getCard();
        game.goTo("lessons");
        frame(game);
        for (int i = 0; i < 5; i++) {
            frame(game, InputEvent.mouseWheel(-1));
        }
        shot(game, shots, p + "10_lessons");
        // Esc from the lessons goes back to the results; Esc on the results goes to the menu.
        frame(game, InputEvent.keyDown(KeyCode.ESCAPE));
        frame(game);
        return new Result(strategy, location, level, card.total(), card.grade(), card.survived(),
                s.getScore().getDecisions().size());
    }

    static List<Result> runAll(long seed) {
        Random rng = new Random(seed);
        List<Result> results = new ArrayList<>();
        for (String strategy : List.of("smart", "random")) {
            for (String loc : List.of("coastal", "riverside", "hillside")) {
                for (int lvl = 1; lvl <= 5; lvl++) {
                    int repeats = strategy.equals("random") ? 3 : 1;
                    for (int i = 0; i < repeats; i++) {
                        boolean shots = shotDir != null && lvl == 4
                                && (strategy.equals("smart") || (i == 0 && loc.equals("riverside")));
                        results.add(play(loc, lvl, rng, strategy, shots));
                    }
                }
            }
        }
        return results;
    }

    /** Balance check: smart play must always survive with grade A or better. */
    static void check(List<Result> results) {
        int minSmart = Integer.MAX_VALUE;
        int maxRandom = Integer.MIN_VALUE;
        for (Result r : results) {
            if (r.strategy().equals("smart")) {
                if (!r.survived()) {
                    throw new AssertionError("smart play did not survive: " + r.loc() + " TCWS " + r.lvl());
                }
                if (r.total() < 80) {
                    throw new AssertionError("smart play scored only " + r.total() + " (" + r.grade() + "): " + r.loc()
                            + " TCWS " + r.lvl());
                }
                minSmart = Math.min(minSmart, r.total());
            } else {
                maxRandom = Math.max(maxRandom, r.total());
            }
        }
        if (maxRandom >= minSmart) {
            throw new AssertionError("random play should score below smart play");
        }
    }

    /** Save a JavaFX image as a PNG file (a small encoder, so the test needs no AWT/ImageIO). */
    static void writePng(WritableImage img, File file) throws IOException {
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        PixelReader px = img.getPixelReader();
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        try (DeflaterOutputStream z = new DeflaterOutputStream(raw)) {
            byte[] row = new byte[1 + w * 3];
            for (int y = 0; y < h; y++) {
                row[0] = 0;   // no filter
                for (int x = 0; x < w; x++) {
                    int argb = px.getArgb(x, y);
                    row[1 + x * 3] = (byte) (argb >> 16);
                    row[2 + x * 3] = (byte) (argb >> 8);
                    row[3 + x * 3] = (byte) argb;
                }
                z.write(row);
            }
        }
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.write(new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});   // PNG signature
            ByteArrayOutputStream ihdr = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(ihdr);
            d.writeInt(w);
            d.writeInt(h);
            d.write(new byte[]{8, 2, 0, 0, 0});   // 8-bit RGB
            chunk(out, "IHDR", ihdr.toByteArray());
            chunk(out, "IDAT", raw.toByteArray());
            chunk(out, "IEND", new byte[0]);
        }
    }

    private static void chunk(DataOutputStream out, String type, byte[] data) throws IOException {
        byte[] t = type.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        out.writeInt(data.length);
        out.write(t);
        out.write(data);
        CRC32 crc = new CRC32();
        crc.update(t);
        crc.update(data);
        out.writeInt((int) crc.getValue());
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length > 0) {
            shotDir = new File(args[0]);
            shotDir.mkdirs();
        }
        // JavaFX objects (fonts, canvases, snapshots) must be used on the JavaFX Application Thread.
        Platform.setImplicitExit(false);
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        started.await();
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                report(runAll(1));
            } catch (Throwable t) {
                failure.set(t);
            } finally {
                done.countDown();
            }
        });
        done.await();
        Platform.exit();
        if (failure.get() != null) {
            failure.get().printStackTrace();
            System.out.println("FAIL");
            System.exit(1);
        }
        System.exit(0);
    }

    static void report(List<Result> results) {
        int minS = 100;
        int maxS = 0;
        int minR = 100;
        int maxR = 0;
        int survivedR = 0;
        int countR = 0;
        for (Result r : results) {
            System.out.println(r);
            if (r.strategy().equals("smart")) {
                minS = Math.min(minS, r.total());
                maxS = Math.max(maxS, r.total());
            } else {
                minR = Math.min(minR, r.total());
                maxR = Math.max(maxR, r.total());
                survivedR += r.survived() ? 1 : 0;
                countR++;
            }
        }
        System.out.println();
        System.out.println(results.size() + " games played without crashing.");
        System.out.println("Smart play: total " + minS + "-" + maxS);
        System.out.println("Random play: total " + minR + "-" + maxR + ", survived " + survivedR + "/" + countR);
        check(results);
        System.out.println("PASS");
    }
}
