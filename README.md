# Typhoon Ready 🌀

*A disaster preparedness game for Philippine households, written in Java with **JavaFX** (Stage, Canvas, GraphicsContext).*

> This is the Java version of the original Python \+ pygame-ce game. The gameplay, story events, educational text, art, scoring and balance are unchanged; only the language and the graphics library are different. See [Converted from Python](#converted-from-python) at the end of section 4\.

> **JavaFX version.** This copy was converted from the earlier Swing / Java2D version. Only the window, input and drawing code changed (see [Converted from Swing to JavaFX](#converted-from-swing-to-javafx)); the game logic, content, scoring and art are the same.

> **Gameplay update.** The game has since been extended beyond the original: harder four-choice questions, drag-to-rank priority questions, a hazard check with harmless look-alikes, and an Evaluation screen at the end.

The player helps a Filipino family prepare for, survive, and recover from a typhoon. Every decision gets immediate feedback ("Tama\! Correct\!" / "Pwede na… Not bad" / "Delikado\! Dangerous\!") with an explanation and a practical tip based on PAGASA, NDRRMC, DOH, and DSWD guidance. Game text is in **English with a Filipino touch**: family names (Nanay Rosa, Tatay Ben, Lola Ising), local words (barangay, sitio, bayanihan, chichirya, trapal) and short Filipino exclamations are kept.

Most questions have four plausible answers: the wrong ones are realistic half-measures and common misconceptions, not obvious jokes. Some questions instead ask you to **drag every option into priority order** (there are no wrong options, only a better or worse order). After the storm you **inspect objects and decide whether each is hazardous or safe**, and the game ends with an **Evaluation**: the percentage of good responses across the whole game.

All art is drawn in code, so the game needs **no image files, no extra libraries, and no internet connection**.

---

## 1\. Installation and running

Requirements: **Java 17 or newer** (a JDK) and the **JavaFX SDK**. JavaFX is no longer bundled with the JDK, so the OpenJFX 21 SDK for Windows is included in `lib/javafx-sdk-21.0.5/`. (On another OS, download the matching SDK from [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/) and unzip it into `lib/`.)

**Windows (easiest):** double-click **`run.bat`**. It finds your JDK (`JAVA_HOME`, the JDKs IntelliJ downloads into `%USERPROFILE%\.jdks`, or `java` on your PATH) and the JavaFX SDK in `lib\`, then starts `TyphoonReady.jar`.

| Script | What it does |
| :---- | :---- |
| `run.bat` | Starts the game (builds it first if `TyphoonReady.jar` is missing) |
| `build.bat` | Recompiles everything in `src\` and rebuilds `TyphoonReady.jar` (run this after editing the code) |
| `test.bat` | Runs the smoke test (60 full games). `test.bat shots` also saves screenshots into `shots\` |

**IntelliJ IDEA:** *File → Open…* and pick this folder. If IntelliJ asks for a JDK, choose any JDK 17+ (e.g. *corretto-22*). The module file `TyphoonReady_JavaFX.iml` already marks `src` / `test` and adds the JavaFX jars from `lib/` as a library, so the code compiles. To **run** it, open `src/typhoonready/Main.java`, press the green ▶ next to `main` once, then edit that run configuration (*Run → Edit Configurations… → Modify options → Add VM options*) and add:

```
--module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls
```

Do the same for `test/typhoonready/SmokeTest.java` to run the smoke test.

**Command line (any OS):**

```sh
# from this folder
javac --release 17 -encoding UTF-8 --module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls -d build/classes -sourcepath src src/typhoonready/Main.java
java --module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls -cp build/classes typhoonready.Main

# or run the jar made by build.bat
java --module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls -jar TyphoonReady.jar
```

If the game crashes, the stack trace is written to `typhoon_ready_error.log` in the folder you ran it from, and a message box tells you so.

### Controls

| Action | Input |
| :---- | :---- |
| Choose / click | Left mouse button |
| Return a purchased item (shop) | Right mouse button |
| Pick a choice on an event card | `1`–`4` or `A`–`D` |
| Reorder a ranking card | Drag a row with the mouse, or click its ▲ / ▼ arrows; `Enter` locks in the order |
| Hazard check: judge an object | Click it, then **Hazardous** / **Safe** (or `H` / `S`); `Esc` goes back |
| Continue a dialog | `Enter` / `Space` |
| Back to menu (asks first) | `Esc` |
| Fullscreen | `F11` |

The window can be resized; the game scales to fit.

---

## 2\. How the game works

### Setup

Choose a **location**, a **typhoon strength**, and a **household** (or press *Random*).

| Location | Main hazard | Example events and hazards |
| :---- | :---- | :---- |
| Coastal barangay (stilt house) | Storm surge, strong winds | Storm Surge Warning, "one last fishing trip", rising sea |
| Riverside urban (row house) | River and flash flooding | River alarm levels, flash flood in the street, contaminated floodwater |
| Hillside / upland | Rain-induced landslide | Landslide warning signs, cracks in walls and ground |

Typhoon strength follows **PAGASA's 5-level Tropical Cyclone Wind Signal (TCWS)**, the scheme in use since 2022:

| TCWS | Winds | Lead time | Cyclone category | In-game prep hours |
| :---- | :---- | :---- | :---- | :---- |
| \#1 | 39–61 km/h | 36 h | Tropical Depression | 20 |
| \#2 | 62–88 km/h | 24 h | Tropical Storm | 16 |
| \#3 | 89–117 km/h | 18 h | Severe Tropical Storm | 14 |
| \#4 | 118–184 km/h | 12 h | Typhoon | 12 |
| \#5 | ≥185 km/h | 12 h | Super Typhoon | 10 |

The household is always Nanay and Tatay plus **1–2 members with special needs**: Lola (maintenance meds), Baby (milk, diapers, clean water), Kuya Jun (PWD, needs early evacuation), or Bantay the dog. Each of these needs adds required supplies and events.

### Stage 1: BEFORE the typhoon

* **Shop (budget ₱3,000–5,000):** 18 items. Items marked with a ★ are essential for *your* household; the water and food quantities scale with the number of people (≈4 L of water per person per day, for 3 days). Some items are traps: chichirya & soda wastes money, and candles are a fire risk.  
* **Prep tasks (limited hours):** listen to the PAGASA bulletin, learn the evacuation route, tie down the roof (needs rope), cover the windows (needs plywood), raise appliances, clear the drains, and so on. A stronger signal means fewer hours, so you have to prioritize.  
* **Go-bag:** pack the items you bought. **Once you evacuate, only the go-bag items are with you.** Choices that need an item you left at home are locked.  
* **Last-minute decisions:** fake news in the group chat, the family emergency plan, pre-emptive evacuation of vulnerable members, and the local warning (storm surge, river alarm, or landslide advisory).  
* **Ranking cards:** *"Only a few hours left"* (rank the prep tasks) and *"The go-bag is almost full"* (rank what to pack). Every option is valid; you drag them from top to lowest priority.

### Stage 2: DURING the typhoon

The storm visibly builds: more rain, wind streaks, flying debris, lightning, a rising flood, a brownout, and the rainfall warning moving from yellow to orange to red. About 12 emergency cards are drawn **based on your location, signal, household, preparations, and earlier choices**, including two ranking cards (*"Phone at 20%"* and *"Leaving the house"*):

* Not tying the roof leads to *"The roof is lifting\!"*; not covering the windows leads to *"The window shattered\!"*  
* Raising your appliances earlier means the flood event costs you nothing extra; otherwise you lose Supplies.  
* Refusing a forced evacuation leads to *"You're trapped\!"*, where a whistle or a charged phone can save you.  
* Evacuating leads to *"At the evacuation center"* (register, hygiene).  
* Lola's meds, Baby's milk, and Bantay's leash events appear only if those members are in your household.

### Stage 3: AFTER the typhoon

1. **Hazard check (90 seconds):** 11–13 objects around the house, each with a neutral name. Click one, read what it looks like, and decide **Hazardous** or **Safe**. Real hazards sit next to harmless look-alikes, so you have to read carefully:

| Hazard | Look-alike that is safe |
| :---- | :---- |
| Cable lying on the wet ground | Cable still clamped high on both ends |
| Murky water you can't see the bottom of | Thin, clear puddle draining into a grate |
| Scattered GI sheets with nails | Sheets stacked, tied, nails removed |
| Rainwater inside an old tire | Tire filled with soil and used as a planter |
| Open water drum with larvae | Drum with its lid on tight |
| Diagonal crack from a window corner | Old hairline cracks in the paint |
| Leaning tree with lifted soil / fresh landslide | Staked young tree / intact gabion wall |

   Every answer is explained right away, and the scene marks the real answer for each object at the end.

2. **Recovery decisions (up to 7):** wait for the LGU all-clear, a *"Back home: what first?"* ranking card, have wet wiring checked, see a doctor about leptospirosis after wading in floodwater, boil water, run generators outdoors (CO poisoning), apply DOH's 4S against dengue, register for DSWD DAFAC relief, and restock the go-bag.

3. **Evaluation:** the percentage of good responses across the whole game, a verdict, and a breakdown by part of the game (see Scoring).

### Game over

The game ends early if any household member's health reaches **0**, or if **Safety** reaches 0\. You still get the Evaluation, the results screen and the lessons review.

---

## 3\. Scoring

Every decision is rated **good (10 pts)**, **ok (5 pts)**, or **bad (0 pts)**, which is 100%, 50% or 0% of a response.

* **Ranking cards** earn partial credit: the closer your order is to the best order, the higher the % match (Spearman footrule distance, so a top priority dropped to the bottom costs much more than two neighbours swapped). 80% or more counts as good, 50% or more as ok. The feedback shows your order next to the best one.  
* **Hazard check:** a correct call is good. Calling a real hazard safe, or never checking it, is bad. Calling a harmless look-alike hazardous is ok (over-cautious). Unchecked look-alikes are not scored.

| Category | Weight | How it's computed |
| :---- | :---- | :---- |
| **Preparedness** | 25% | 50% essential-item coverage (quantities matter) \+ 35% of the location's relevant prep tasks done (relative to what fit in your hours) \+ 15% of essential go-bag items actually packed |
| **Decision-Making** | 30% | Average % of every response: event choices, ranking cards and hazard-check judgments |
| **Resource Management** | 15% | Starts at 100: −8 per wasted item (junk, or items for needs your family doesn't have), −5 per unit of overstock (more than 2× the need), −8 per essential you skipped while you still had money for it, −10 if more than 35% of the budget was left unused, plus or minus event effects (e.g. hoarding relief) |
| **Safety** | 30% | Average of the Safety meter and the family's average health at the end |

**Total → grade:** S ≥ 90 *"Bayani ng Barangay (Barangay Hero)"* · A ≥ 80 *"Ready Neighbor"* · B ≥ 70 *"Alert Resident"* · C ≥ 60 *"Somewhat Prepared"* · D *"Still Needs Practice"*. A game that ends early is capped at 59 points (grade D).

**Evaluation screen:** shown first when the game ends. It gives the overall percentage of good responses (the same average as Decision-Making), a verdict (**Excellent** ≥ 85, **Good** ≥ 70, **Fair** ≥ 50, **Poor** below 50), the count of good / half-right / risky answers, a bar for each part of the game (Before, During, Hazard check, Recovery), your strongest and weakest part, and up to three risky answers to review.

The **Lessons** screen lists every decision you made, what you picked, why it was right or wrong, and the tip.

**Live meters (HUD):** Safety, Health (the household average plus a bar for each member), Supplies, Morale, plus Budget and Hours during the Before stage.

---

## 4\. Code structure (OOP)

```
TyphoonReady_Java/
├── run.bat, build.bat, test.bat     # Windows launchers (find_java.bat locates your JDK and JavaFX)
├── lib/javafx-sdk-21.0.5/           # OpenJFX SDK (JavaFX jars and native libraries)
├── TyphoonReady.jar                 # the game, made by build.bat
├── TyphoonReady_JavaFX.iml          # IntelliJ module file (src, test, JavaFX library)
├── test/typhoonready/SmokeTest.java # full-playthrough test, no window (see "Testing")
└── src/typhoonready/
    ├── Main.java                    # entry point (extends javafx.application.Application) + crash logging
    ├── Config.java                  # window size, color tokens, gameplay constants, weights
    ├── Game.java                    # Game: screen Canvas, one frame at a time, scene switching
    ├── GameWindow.java              # the JavaFX Stage: input, AnimationTimer loop, scaling, fullscreen
    ├── GameState.java               # one playthrough (+ TaskException, LogEntry, StatDelta, Outcome)
    ├── data/Content.java            # ALL educational content as plain data (items, tasks, events, ranking cards, hazard-check spots)
    ├── models/
    │   ├── WindSignal.java, Location.java, Typhoon.java
    │   ├── Member.java, Household.java
    │   ├── Item.java, Task.java, Inventory.java, InventoryException.java (+ 3 subclasses)
    │   ├── Conditions.java, Choice.java, Variant.java, Event.java, EventLibrary.java
    │   └── ScoreKeeper.java, ScoreCard.java
    ├── scenes/
    │   ├── Scene.java               # abstract Scene
    │   ├── Scenes.java              # scene registry used by Game.goTo(name)
    │   ├── TitleScene, HowToScene, SetupScene
    │   ├── BeforeScene.java         # shop, tasks, go-bag
    │   ├── EventStageScene.java     # shared card engine (abstract) + ChoiceCard.java
    │   ├── BeforeEventsScene, DuringScene, AfterEventsScene
    │   ├── HazardHuntScene.java     # hazard check: real hazards and safe look-alikes
    │   ├── EvaluationScene.java     # end-of-game evaluation percentage
    │   └── ResultsScene, LessonsScene
    └── ui/
        ├── Rect.java, InputEvent.java   # pygame-style rectangle and input event (JavaFX KeyCode)
        ├── Colors.java              # 0-255 RGB helpers for javafx.scene.paint.Color
        ├── Fonts.java               # font cache, glyph fallbacks, word wrap
        ├── Draw.java                # text, paragraphs, cards, shapes, progress bars
        ├── Button.java, Toast.java
        ├── Modal.java               # abstract → ConfirmModal / FeedbackModal / InfoModal / JudgeModal / RankFeedbackModal
        ├── Pen.java, Art.java       # Pen + code-drawn sprites, sprite cache
        ├── Weather.java, Diorama.java   # weather particles, scene painter
        └── Hud.java                 # top bar, stat meters, family panel
```

### Class diagram

The as-built class diagrams (also Figures 5 and 6 in the project proposal). `docs/` holds the PNG and SVG versions and `docs/make_class_diagrams.py`, which regenerates the SVGs; render them to PNG in any browser.

![Class diagram: the JavaFX entry point, the game loop, scenes and modals](docs/class_diagram_app_scenes.png)

![Class diagram: game state, typhoon, household, inventory, events and scoring](docs/class_diagram_models.png)

The same structure as a Mermaid diagram (GitHub renders it automatically):

```mermaid
classDiagram
    direction LR
    class Game { -state: GameState; -scene: Scene; +goTo(name); +step(events, dt) }
    class GameWindow { -game: Game; +start() }
    class Scene { <<abstract>> +handleEvent(); +update(dt); +draw(); #render()* }
    class EventStageScene { <<abstract>> +stage()*; #advance(); +pick(i); +moveRank(from, to); +submitRanking(); #finish()* }
    GameWindow --> Game
    Scene <|-- TitleScene
    Scene <|-- HowToScene
    Scene <|-- SetupScene
    Scene <|-- BeforeScene
    Scene <|-- HazardHuntScene
    Scene <|-- EvaluationScene
    Scene <|-- ResultsScene
    Scene <|-- LessonsScene
    Scene <|-- EventStageScene
    EventStageScene <|-- BeforeEventsScene
    EventStageScene <|-- DuringScene
    EventStageScene <|-- AfterEventsScene

    class GameState { -stats; -flags; -tasksDone; +choose(); +chooseRanking(); +recordSpot(); +applyEffects(); +hasItem() }
    class ScoreKeeper { -decisions; +recordPercent(); +evaluationPercent(); +groups(); +compute() }
    Game o-- Scene
    Game o-- GameState
    GameState *-- Typhoon
    GameState *-- Household
    GameState *-- Inventory
    GameState *-- EventLibrary
    GameState *-- ScoreKeeper
    Typhoon --> WindSignal
    Typhoon --> Location
    Household *-- "1..*" Member
    Inventory o-- "*" Item
    EventLibrary *-- "*" Event
    Event *-- "0..4" Choice
    Event *-- "0..5" RankItem
    Content *-- "*" Spot
    GameState ..> Spot : uses
    Event *-- "*" Variant
    Event --> Conditions
    ScoreKeeper ..> ScoreCard : creates

    class Modal { <<abstract>> +draw()* }
    Modal <|-- ConfirmModal
    Modal <|-- FeedbackModal
    Modal <|-- InfoModal
    Modal <|-- JudgeModal
    Modal <|-- RankFeedbackModal
    HazardHuntScene ..> JudgeModal : opens
    EventStageScene ..> RankFeedbackModal : opens
    Scene o-- Modal

    class InventoryException
    RuntimeException <|-- InventoryException
    InventoryException <|-- InsufficientFunds
    InventoryException <|-- ItemNotOwned
    InventoryException <|-- NotGoBagItem
```

&nbsp;

### OOP principles used

* **Abstraction and inheritance:** `Scene` is an `abstract class` with the abstract `render()` method; eleven concrete scenes extend it. `EventStageScene` is an abstract intermediate class, and its three subclasses override only what differs (`stage()`, `mood()`, `plan()`, `intro()`, `finish()`). `Modal` is abstract too, with five subclasses.  
* **Polymorphism:** `Game` calls `scene.handleEvent / update / draw` without knowing which scene is active. The same goes for the `Modal` subclasses inside a scene. The same `Event` class is shown either as a multiple-choice card or as a drag-to-rank list (`event.isRanking()`).  
* **Encapsulation and validation:** fields are `private` and reached through getters. `Inventory` guards its own state: `buy()` throws `InventoryException.InsufficientFunds`, `pack()` throws `NotGoBagItem` or `ItemNotOwned`, and `GameState.toggleTask()` throws `TaskException`. Scenes catch these and show the message as a toast.  
* **Composition:** `GameState` is built from `Typhoon`, `Household`, `Inventory`, `EventLibrary`, and `ScoreKeeper`.  
* **Immutable value objects:** fixed data (`Item`, `Task`, `WindSignal`, `Location`, `ScoreCard`, `LogEntry`, `RankItem`, `Spot`, `Decision`, `RankOutcome`…) are Java `record`s.  
* **Data-driven design:** every event, item, task, and hazard lives in `data/Content.java` as plain data. `EventLibrary` and `Conditions` decide what applies, so you can add a new scenario without changing any game logic.  
* **Low coupling:** scenes never refer to each other. They call `game.goTo("name")`, which looks the scene up in a registry (`scenes/Scenes.java`). The game logic (`models`, `GameState`) knows nothing about the window, so it can be tested without one.

### Error handling

* Purchases, refunds, packing, and tasks are validated in the models and reported in-game.  
* Locked choices show what you're missing (e.g. *"Needs: Flashlight (in the go-bag)"*).  
* Leaving the shop with an empty go-bag, unused hours, or unused money asks for confirmation first.  
* Missing font glyphs fall back to safe characters (e.g. `₱` becomes `P`).  
* Any uncaught exception is written to `typhoon_ready_error.log` and shown in a message box.

### Adding content

To add an event, add it to `events()` in `data/Content.java`:

```java
events.add(new Event("d_new", "during", 58, "…", "… {evac_center} …")
        .kind("alert")
        .when(when().locations("riverside").minSignal(3).unlessFlags("evacuated"))
        .choice(new Choice("…", "good", "…").tip("…").effect("safety", 10).requires("item:radio"))
        .choice(new Choice("…", "bad", "…").effect("health", -10)));
```

A ranking card lists its options **in the best order**; the game shuffles them for the player:

```java
events.add(new Event("r_d_new", "during", 30, "…", "Drag these into order, from FIRST to LAST.")
        .rankItem("Top priority", "why it comes first")
        .rankItem("…", "…")
        .rankLesson("The lesson shown afterwards.", "An optional tip.")
        .rankEffect("safety", 5));    // applied for a good order, reversed for a bad one
```

Hazard-check objects are `spot(...)` entries in `Content.java` (`hazardous` true or false, a neutral label, what the player sees, and the explanation); their positions per location are in `HazardHuntScene.LAYOUTS`.

Supported effect keys are `safety`, `morale`, `supplies`, `health`, `resource`, `water_level`, and `h:<role>`. Supported conditions are `locations`, `minSignal`, `maxSignal`, `needsAny`, `ifFlags`, `unlessFlags`, `ifTasks`, `unlessTasks`, `ifItems`, `unlessItems`, and `gobagEmpty`.

### Testing

`test/typhoonready/SmokeTest.java` plays 60 complete games without opening a window: every location × every TCWS level, once with a "smart" strategy and three times with random choices. Each game goes through all three stages, every ranking card (smart play submits the best order, random play a shuffled one), the hazard check (smart play judges every object correctly, random play guesses), the Evaluation, results, and lessons, and also tries invalid shop operations. The test fails if a game crashes, gets stuck, shows an event with no available choice, or if smart play doesn't survive with a total of at least 80 and beat every random game.

```sh
test.bat                 # Windows: prints PASS at the end
test.bat shots           # also saves screenshots of every screen into shots\
# any OS:
javac --release 17 -encoding UTF-8 --module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls -d build/test-classes -sourcepath "src:test" test/typhoonready/SmokeTest.java
java --module-path lib/javafx-sdk-21.0.5/lib --add-modules javafx.controls -cp build/test-classes typhoonready.SmokeTest
```

(On Windows, use `"src;test"` in the `-sourcepath`.) The test starts the JavaFX toolkit with `Platform.startup()` and plays every game on the JavaFX Application Thread, but never shows a window; screenshots come from `Canvas.snapshot()`.

### Converted from Swing to JavaFX

| Swing / AWT (old) | JavaFX (now) |
| :---- | :---- |
| `Main` \+ `SwingUtilities.invokeLater` | `Main extends Application`, `start(Stage)` |
| `GameWindow extends JPanel` inside a `JFrame` | `GameWindow` builds a `Stage` \+ `Scene` with a `StackPane` |
| `javax.swing.Timer` (60 FPS) | `AnimationTimer` |
| `BufferedImage` screen, scaled in `paintComponent` | `Canvas` (1280 x 720), scaled with `setScaleX/Y` |
| `Graphics2D` | `GraphicsContext` (every `render`/`draw` method) |
| `java.awt.Color` | `javafx.scene.paint.Color` (+ `ui/Colors` for 0-255 values) |
| `Font` / `FontMetrics` | `javafx.scene.text.Font`, measured with a `Text` node (`ui/Fonts`) |
| `KeyEvent.VK_*` int codes | `javafx.scene.input.KeyCode` |
| `MouseAdapter`, `MouseWheelEvent` | `setOnMousePressed/Moved/Dragged`, `setOnScroll` |
| `Path2D`, `RoundRectangle2D`, `Arc2D` | `GraphicsContext` path calls, `fillRoundRect`, `strokeArc` |
| `GradientPaint` | `LinearGradient` |
| `Area.subtract` (flood waves) | `javafx.scene.shape.Shape.subtract` |
| `AlphaComposite`, `clipRect`, `AffineTransform` | `setGlobalAlpha`, `clip()`, `save/translate/rotate/restore` |
| Sprite cache of `BufferedImage`s | Sprites drawn once on a `Canvas`, cached as `Image` via `snapshot()` |
| `JOptionPane` crash message | `Alert` |
| `ImageIO` screenshots (test) | `Canvas.snapshot()` \+ a small PNG writer |

### Converted from Python

Every Python module has a Java counterpart with the same responsibilities and the same method names (in camelCase):

| Python (pygame-ce) | Java (first Swing / Java2D, now JavaFX) |
| :---- | :---- |
| `main.py` | `Main.java` |
| `typhoon_ready/config.py` | `Config.java` |
| `typhoon_ready/game.py` | `Game.java` (frame logic) \+ `GameWindow.java` (window, replaces `pygame.display`) |
| `typhoon_ready/state.py` | `GameState.java` |
| `data/content.py` | `data/Content.java` (same events, items and rules; text translated to English) |
| `models/typhoon.py` | `WindSignal`, `Location`, `Typhoon` |
| `models/household.py` | `Member`, `Household` |
| `models/inventory.py` | `Item`, `Inventory`, `InventoryException` (+ `InsufficientFunds`, `ItemNotOwned`, `NotGoBagItem`) |
| `models/scenario.py` | `Conditions` (`check_conditions`, `token_met`), `Choice`, `Variant`, `Event`, `EventLibrary` |
| `models/scoring.py` | `ScoreKeeper`, `ScoreCard` |
| `scenes/*.py` | one Java class per scene; `scenes/__init__.py` → `Scenes.java`; `ChoiceCard` has its own file |
| `ui/fonts.py`, `ui/widgets.py` | `Fonts`, `Draw`, `Button`, `Toast`, `Modal`, `ConfirmModal`, `FeedbackModal`, `InfoModal` |
| `ui/art.py`, `ui/effects.py`, `ui/hud.py` | `Pen`, `Art`, `Weather`, `Diorama`, `Hud` |
| `pygame.Rect`, `pygame.event` | `ui/Rect.java`, `ui/InputEvent.java` |
| `tests/smoke_test.py` | `test/typhoonready/SmokeTest.java` |

The conversion was checked by playing 480 scripted games (every location × signal × family mix × four choice patterns) through both the Python and the Java game logic: budgets, stat changes, locked choices, story flags, scores, grades and notes matched line for line.

---

## 5\. Sample gameplay walkthroughs

### Scenario A: Coastal barangay, TCWS \#4 (Typhoon), family with Lola and Bantay

**Before.** Budget ₱4,000, 12 prep hours. The ★ items are 3× water, 2× canned goods, flashlight, batteries, radio, first aid, docs pouch, whistle, hygiene kit, Lola's meds, and pet food. They cost ₱3,400, which leaves ₱600: enough for rope (₱150) but not also plywood (₱550) and a powerbank (₱700). Choosing rope lets you do *Tie down and secure the roof* (3h). With 12 hours you can't do everything, so you prioritize the bulletin, the evac route, the roof, raising appliances, the docs, and charging.

- *Viral post:* "Signal No. 5 na daw, may tsunami pa\!" → **Verify with PAGASA** → *Tama\! Correct\!* (a typhoon doesn't cause a tsunami; the coastal threat is storm surge).  
- *Pre-emptive evacuation* for Lola → **bring her now with her meds** → \+10 Safety.  
- *Storm Surge Warning (2–3 m):* neighbor says "Tara, let's go watch the waves\!" → **refuse and prepare to evacuate**.  
- *Huling biyahe?* Gale Warning → **don't sail; secure the boat**.

**During.** *Brownout* → flashlight (you bought one). *Flying GI sheets\!* → stay inside, away from windows. Because you **didn't cover the windows**, *The window shattered\!* appears → move rooms and wear slippers. *The sea is rising\!* → evacuate inland now (sets *evacuated*; from here on, only go-bag items count). *At the evacuation center* → register with the camp manager. *Suddenly it's quiet…* (the eye) → stay inside. *Time for Lola's medicine* → meds are in the go-bag → \+10 Lola's health.

**After.** Hazard check: the fallen wire, murky floodwater, scattered GI sheets, the tire with water, the open drum and the leaning tree are hazardous; the clamped cable, the clear puddle, the stacked sheets, the tire planter and the covered drum are safe. *Can we go home now?* → wait for the LGU all-clear. *Still flooded on the road* → don't wade. *Turn the power back on?* → have an electrician check first. *Generator* → outdoors only (CO). **Typical result: A–S.**

### Scenario B: Riverside urban, TCWS \#2 (Tropical Storm), family with Baby Mika

**Before.** Budget ₱3,800, 16 hours. Milk & diapers are ★ for Baby. *River at 2nd alarm* → raise your things and get ready to evacuate (in many LGUs, the 3rd alarm means forced evacuation).

**During.** If you **skipped** *Raise appliances and belongings*, the flood card says *"the ref and TV are already soaked"* (−15 Supplies, −10 Resources). *Pumapasok ang baha\!* → turn off the main switch while it's still dry. *Rushing flood in the street* → **don't cross** (15 cm of moving water can knock you down). If you refuse the forced evacuation, you get *You're trapped\!*; the whistle choice stays locked if you didn't buy a whistle. *Baby is crying* → milk made with bottled water (the bad option, tap water, costs −25 of Baby's health).

**After.** Leptospirosis (only if someone waded) → see a doctor at the health center, don't self-medicate. *Standing water* → DOH 4S (Search and destroy). *Help and relief* → document the damage and register for **DAFAC**. **Common mistake:** buying chichirya & soda instead of a second canned-goods pack, which costs Resource score.

### Scenario C: Hillside, TCWS \#5 (Super Typhoon), family with Kuya Jun (PWD)

**Before.** Budget ₱3,300 but only **10 hours**. *Landslide advisory* → learn the warning signs. *Pre-emptive evacuation* → bring Kuya Jun early (PWDs are prioritized; it's harder once the storm hits).

**During.** *Rumbling from the mountain* (rumbling, muddy creek, new cracks) → evacuate immediately; choosing "check the creek" costs −20 Safety and −15 Health. *Suddenly it's quiet…* → it's the eye, stay put. *The family is hungry* → if you're at home, never cook with charcoal indoors (carbon monoxide).

**After.** *Cracks in the wall and ground* → don't move back in; report it to the MDRRMO or an engineer. The hazard check includes the **landslide** (next to a safe gabion wall) and a **diagonal wall crack** (next to harmless hairline cracks in the paint). **A careless run** (skipping the evacuation or going outside during the eye) usually ends early with grade D, and the lessons screen explains each mistake.

---

## 6\. Educational sources the content follows

* **PAGASA:** TCWS \#1–5 (2022 scheme), rainfall warnings (Yellow 7.5–15, Orange 15–30, Red \>30 mm/h), storm surge and gale warnings, and the eye of a tropical cyclone.  
* **NDRRMC / OCD:** family emergency plan, go-bag contents (3 days of supplies), pre-emptive and forced evacuation.  
* **RA 10121** (Philippine DRRM Act of 2010): the LGU / LDRRMO role in pre-emptive and forced evacuation.  
* **DOH:** leptospirosis exposure and consultation, the dengue **4S** strategy, safe drinking water, and CO poisoning.  
* **DSWD:** Disaster Assistance Family Access Card (**DAFAC**).  
* **MGB:** geohazard maps and landslide warning signs.

Typhoon names in the game (Unos, Sigwa, Daluyong…) are **fictional**. The signal badge colors are a game color scale, **not** official PAGASA colors. This is an educational game: in a real emergency, always follow official PAGASA advisories and your LGU's instructions. Emergency hotline: **911**.