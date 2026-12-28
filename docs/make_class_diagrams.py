"""Generates the two Typhoon Ready UML class diagrams as SVG (same visual style as the originals)."""
import math, html

BORDER = "#2F7D5B"
FILLS = {"core": "#E8F3EE", "record": "#FDF6DA", "ext": "#F0F0F0", "plain": "#FFFFFF"}
LINE = "#3A3A3A"
FONT = "Segoe UI, Arial, sans-serif"
ROW = 24


class Box:
    def __init__(self, name, x, y, w, stereo=None, attrs=(), methods=(), fill="plain", compact=False):
        self.name, self.x, self.y, self.w = name, x, y, w
        self.stereo, self.attrs, self.methods, self.fill = stereo, list(attrs), list(methods), fill
        self.head = 68 if stereo else 44
        self.h = self.head
        for comp in (self.attrs, self.methods):
            if comp:
                self.h += 12 + ROW * len(comp)

    # anchor helpers
    def top(self, dx=0): return (self.x + self.w / 2 + dx, self.y)
    def bottom(self, dx=0): return (self.x + self.w / 2 + dx, self.y + self.h)
    def left(self, dy=0): return (self.x, self.y + self.h / 2 + dy)
    def right(self, dy=0): return (self.x + self.w, self.y + self.h / 2 + dy)

    def svg(self):
        o = []
        o.append(f'<rect x="{self.x}" y="{self.y}" width="{self.w}" height="{self.h}" fill="white" stroke="{BORDER}" stroke-width="2"/>')
        o.append(f'<rect x="{self.x+1}" y="{self.y+1}" width="{self.w-2}" height="{self.head-1}" fill="{FILLS[self.fill]}"/>')
        cx = self.x + self.w / 2
        if self.stereo:
            o.append(f'<text x="{cx}" y="{self.y+28}" font-size="17" text-anchor="middle">{html.escape(self.stereo)}</text>')
            o.append(f'<text x="{cx}" y="{self.y+54}" font-size="20" font-weight="700" text-anchor="middle">{html.escape(self.name)}</text>')
        else:
            o.append(f'<text x="{cx}" y="{self.y+29}" font-size="20" font-weight="700" text-anchor="middle">{html.escape(self.name)}</text>')
        y = self.y + self.head
        for comp in (self.attrs, self.methods):
            if not comp:
                continue
            o.append(f'<line x1="{self.x}" y1="{y}" x2="{self.x+self.w}" y2="{y}" stroke="{BORDER}" stroke-width="2"/>')
            if self.fill != "plain":
                o.append(f'<rect x="{self.x+1}" y="{y+1}" width="{self.w-2}" height="{12+ROW*len(comp)-2}" fill="{FILLS[self.fill]}"/>')
            ty = y + 6
            for line in comp:
                ty += ROW
                o.append(f'<text x="{self.x+16}" y="{ty-5}" font-size="17">{html.escape(line)}</text>')
            y += 12 + ROW * len(comp)
        return "\n".join(o)


def _unit(a, b):
    dx, dy = b[0] - a[0], b[1] - a[1]
    d = math.hypot(dx, dy) or 1
    return dx / d, dy / d


def edge(pts, start=None, end=None, dashed=False, label=None, label_at=0.5, label_off=(0, -8), mult=None):
    """pts: polyline points. start/end markers: 'tri' (hollow triangle), 'diamond', 'odiamond', 'arrow'."""
    o = []
    p = [list(q) for q in pts]
    # shorten the line under markers
    def marker(tip, toward, kind):
        ux, uy = _unit(tip, toward)
        px, py = -uy, ux
        if kind == "tri":
            L, W = 18, 10
            pts_ = [tip, (tip[0]+ux*L+px*W, tip[1]+uy*L+py*W), (tip[0]+ux*L-px*W, tip[1]+uy*L-py*W)]
            return f'<polygon points="{" ".join(f"{a:.1f},{b:.1f}" for a,b in pts_)}" fill="white" stroke="{LINE}" stroke-width="2"/>', L
        if kind in ("diamond", "odiamond"):
            L, W = 26, 8
            mid = (tip[0]+ux*L/2, tip[1]+uy*L/2)
            pts_ = [tip, (mid[0]+px*W, mid[1]+py*W), (tip[0]+ux*L, tip[1]+uy*L), (mid[0]-px*W, mid[1]-py*W)]
            fill = LINE if kind == "diamond" else "white"
            return f'<polygon points="{" ".join(f"{a:.1f},{b:.1f}" for a,b in pts_)}" fill="{fill}" stroke="{LINE}" stroke-width="2"/>', L
        if kind == "arrow":
            L, W = 14, 7
            a1 = (tip[0]+ux*L+px*W, tip[1]+uy*L+py*W); a2 = (tip[0]+ux*L-px*W, tip[1]+uy*L-py*W)
            return f'<polyline points="{a1[0]:.1f},{a1[1]:.1f} {tip[0]:.1f},{tip[1]:.1f} {a2[0]:.1f},{a2[1]:.1f}" fill="none" stroke="{LINE}" stroke-width="2"/>', 0
        return "", 0
    marks = []
    if start:
        m, L = marker(p[0], p[1], start); marks.append(m)
        ux, uy = _unit(p[0], p[1]); p[0] = [p[0][0]+ux*L, p[0][1]+uy*L]
    if end:
        m, L = marker(p[-1], p[-2], end); marks.append(m)
        ux, uy = _unit(p[-1], p[-2]); p[-1] = [p[-1][0]+ux*L, p[-1][1]+uy*L]
    dash = ' stroke-dasharray="9,7"' if dashed else ""
    o.append(f'<polyline points="{" ".join(f"{a:.1f},{b:.1f}" for a,b in p)}" fill="none" stroke="{LINE}" stroke-width="2"{dash}/>')
    o += marks
    if label:
        a, b = pts[0], pts[-1]
        lx = a[0] + (b[0]-a[0]) * label_at + label_off[0]
        ly = a[1] + (b[1]-a[1]) * label_at + label_off[1]
        o.append(f'<rect x="{lx-len(label)*4.6-4}" y="{ly-15}" width="{len(label)*9.2+8}" height="20" fill="white"/>')
        o.append(f'<text x="{lx}" y="{ly}" font-size="16" fill="#444" text-anchor="middle">{html.escape(label)}</text>')
    if mult:
        for (mx, my, mt) in mult:
            o.append(f'<text x="{mx}" y="{my}" font-size="16" fill="#444">{html.escape(mt)}</text>')
    return "\n".join(o)


def bus(parent_pt, children, bus_y):
    """Generalization: children connect up to one bus line, then one hollow triangle at the parent."""
    o = []
    xs = [c[0] for c in children] + [parent_pt[0]]
    o.append(f'<line x1="{min(xs)}" y1="{bus_y}" x2="{max(xs)}" y2="{bus_y}" stroke="{LINE}" stroke-width="2"/>')
    for c in children:
        o.append(f'<line x1="{c[0]}" y1="{c[1]}" x2="{c[0]}" y2="{bus_y}" stroke="{LINE}" stroke-width="2"/>')
    o.append(edge([(parent_pt[0], bus_y), parent_pt], end="tri"))
    return "\n".join(o)


def page(w, h, body):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" '
            f'font-family="{FONT}" fill="#1F1F1F"><rect width="{w}" height="{h}" fill="white"/>\n{body}\n</svg>')


# =============================================================================== Figure 5: app / scenes
def figure_scenes():
    B = {}
    B["app"] = Box("Application", 28, 28, 280, "«JavaFX»", methods=["+ start(Stage): void {abstract}"], fill="ext")
    B["main"] = Box("Main", 28, 185, 290, methods=["+ start(Stage): void", "+ reportCrash(ex, owner): void"])
    B["win"] = Box("GameWindow", 628, 28, 236, attrs=["- stage: Stage", "- canvas: Canvas", "- timer: AnimationTimer"], methods=["+ start(): void"])
    B["game"] = Box("Game", 628, 270, 228, attrs=["- state: GameState", "- scene: Scene", "- screen: Canvas"], methods=["+ goTo(name): void", "+ step(events, dt): void"])
    B["reg"] = Box("Scenes", 28, 350, 460, "«registry»", methods=["+ SCENES: Map<String, Function<Game, Scene>>"], fill="record")
    B["scene"] = Box("Scene", 1028, 85, 258, "«abstract»", attrs=["# game: Game", "# modal: Modal"],
                     methods=["+ handleEvent(e): void", "+ update(dt): void", "+ draw(g): void", "# render(g): void {abstract}"], fill="core")
    B["modal"] = Box("Modal", 1640, 28, 246, "«abstract»", attrs=["# closed: boolean"], methods=["+ handleEvent(e): void", "+ draw(g): void {abstract}"], fill="core")
    mods = [("ConfirmModal", 150, []), ("FeedbackModal", 166, []), ("InfoModal", 112, []),
            ("JudgeModal", 200, ["+ onJudge(hazardous)"]), ("RankFeedbackModal", 230, ["- outcome: RankOutcome"])]
    x = 1300; mb = []
    for n, w, extra in mods:
        b = Box(n, x, 290, w, methods=extra); B[n] = b; mb.append(b); x += w + 12
    scenes = [("TitleScene", 130, []), ("HowToScene", 157, []), ("SetupScene", 144, []), ("BeforeScene", 153, []),
              ("HazardHuntScene", 218, ["+ judge(id, hazardous)"]), ("EvaluationScene", 190, ["+ getPercent(): int"]),
              ("ResultsScene", 157, []), ("LessonsScene", 162, [])]
    x = 28; sb = []
    for n, w, extra in scenes:
        b = Box(n, x, 672, w, methods=["# render(g)"] + extra); B[n] = b; sb.append(b); x += w + 18
    B["ess"] = Box("EventStageScene", 1560, 560, 330, "«abstract»", attrs=["# event: Event", "# rankOrder: List<Integer>"],
                   methods=["+ stage(): String {abstract}", "# advance(): void", "+ pick(i): void", "+ moveRank(from, to): void",
                            "+ submitRanking(): void", "# finish(): void {abstract}"], fill="core")
    subs = [("BeforeEventsScene", 216), ("DuringScene", 176), ("AfterEventsScene", 202)]
    x = 1330; eb = []
    for n, w in subs:
        b = Box(n, x, 0, w, methods=["+ stage(), finish()"]); B[n] = b; eb.append(b); x += w + 22
    ytop = B["ess"].y + B["ess"].h + 60
    for b in eb:
        b.y = ytop

    E = []
    E.append(edge([B["main"].top(), B["app"].bottom()], end="tri"))
    E.append(edge([B["main"].right(-20), B["win"].left(-20)], end="arrow", label="creates", label_at=0.6, label_off=(0, -6)))
    E.append(edge([B["win"].bottom(), B["game"].top()], end="arrow", label="runs", label_at=0.5, label_off=(26, 6)))
    E.append(edge([B["game"].left(-20), B["reg"].right()], end="arrow", dashed=True, label="uses", label_off=(0, -4)))
    E.append(edge([(B["game"].x + B["game"].w, B["game"].y + 55), (B["scene"].x, B["scene"].y + 175)], start="odiamond", label="1", label_at=0.55, label_off=(0, -6)))
    E.append(edge([(B["scene"].x + B["scene"].w, B["scene"].y + 100), (B["modal"].x, B["modal"].y + 110)], start="odiamond", label="0..1", label_at=0.6, label_off=(0, -8)))
    E.append(bus(B["modal"].bottom(), [b.top() for b in mb], 250))
    E.append(bus(B["scene"].bottom(), [b.top() for b in sb] + [B["ess"].top()], 535))
    E.append(bus(B["ess"].bottom(), [b.top() for b in eb], ytop - 22))
    # dependencies of the new interactive features
    rx = B["RankFeedbackModal"].x + B["RankFeedbackModal"].w / 2
    E.append(edge([(B["ess"].x + B["ess"].w, B["ess"].y + 60), (rx, B["ess"].y + 60), (rx, 290 + B["RankFeedbackModal"].h)],
                  end="arrow", dashed=True))
    E.append(f'<text x="{rx + 10}" y="{(B["ess"].y + 60 + 290 + B["RankFeedbackModal"].h)/2}" font-size="16" fill="#444">opens</text>')
    hh = B["HazardHuntScene"]; jm = B["JudgeModal"]
    E.append(edge([(hh.x + hh.w - 30, hh.y), (hh.x + hh.w - 30, 470), (jm.x + 40, 470), (jm.x + 40, jm.y + jm.h)], end="arrow", dashed=True))
    E.append(f'<text x="{(hh.x + jm.x)/2 + 60}" y="462" font-size="16" fill="#444">opens</text>')
    body = "\n".join(E) + "\n" + "\n".join(b.svg() for b in B.values())
    H = max(b.y + b.h for b in B.values()) + 30
    return page(2240, H, body)


# =============================================================================== Figure 6: models
def figure_models():
    B = {}
    B["content"] = Box("Content", 26, 26, 280, "«data»", methods=["+ SPOTS: Map<String, Spot>", "+ events(): List<Event>"], fill="record")
    B["spot"] = Box("Spot", 330, 26, 210, "«record»", attrs=["id, label, hazardous", "look, info"], fill="record")
    B["gs"] = Box("GameState", 620, 26, 500, attrs=["- stats: Map<String, Integer>", "- flags: Set<String>", "- tasksDone: Set<String>", "- hoursLeft: int"],
                  methods=["+ choose(stage, event, choice): Outcome", "+ chooseRanking(stage, event, order): RankOutcome",
                           "+ recordSpot(spot, saidHazardous): String", "+ toggleTask(id): boolean", "+ gameOverReason(): String"], fill="core")
    B["sk"] = Box("ScoreKeeper", 1420, 26, 360, attrs=["- decisions: List<Decision>"],
                  methods=["+ record(stage, id, quality): int", "+ recordPercent(stage, id, pct): void", "+ evaluationPercent(): int",
                           "+ groups(): List<Group>", "+ compute(state): ScoreCard"])
    B["card"] = Box("ScoreCard", 1880, 26, 190, "«record»", attrs=["total, grade, survived"], fill="record")
    B["dec"] = Box("Decision", 1880, 160, 190, "«record»", attrs=["stage, eventId", "quality, percent"], fill="record")
    B["ty"] = Box("Typhoon", 26, 300, 212, attrs=["- name: String"], methods=["+ rainfallAt(p): String", "+ intensityAt(p): double"])
    B["ws"] = Box("WindSignal", 26, 540, 218, "«record»", attrs=["level, windMin, windMax", "category, prepHours"], fill="record")
    B["loc"] = Box("Location", 290, 540, 200, "«record»", attrs=["id, name, hazard", "relevantTasks, hazards"], fill="record")
    B["hh"] = Box("Household", 556, 470, 238, attrs=["- members: List<Member>"], methods=["+ needs(): Set<String>", "+ averageHealth(): double"])
    B["mem"] = Box("Member", 556, 690, 202, attrs=["- name, role: String", "- health: int"], methods=["+ changeHealth(n): int"])
    B["inv"] = Box("Inventory", 862, 470, 262, attrs=["- budget: int", "- items: Map<String, Integer>", "- gobag: Set<String>"],
                   methods=["+ buy(id): Item", "+ refund(id): Item", "+ pack(id): void"])
    B["item"] = Box("Item", 862, 790, 168, "«record»", attrs=["id, name, price", "gobag, need, kind"], fill="record")
    B["lib"] = Box("EventLibrary", 1190, 470, 292, attrs=["- events: List<Event>"], methods=["+ nextEvent(stage, state, ...): Event"])
    B["rte"] = Box("RuntimeException", 1190, 640, 192, "«Java»", fill="ext")
    B["ie"] = Box("InventoryException", 1172, 780, 202)
    ex = [("InsufficientFunds", 182), ("ItemNotOwned", 166), ("NotGoBagItem", 162)]
    x = 1000; eb = []
    for n, w in ex:
        b = Box(n, x, 940, w); B[n] = b; eb.append(b); x += w + 22
    B["cond"] = Box("Conditions", 1640, 470, 210, methods=["+ check(state): boolean"])
    B["ev"] = Box("Event", 1520, 610, 300, attrs=["- id, stage, title: String", "- kind: String", "- rankItems: List<RankItem>"],
                  methods=["+ choice(c): Event", "+ when(c): Event", "+ rankItem(text, why): Event", "+ rankAccuracy(order): double"])
    B["rank"] = Box("RankItem", 1880, 680, 180, "«record»", attrs=["text, why"], fill="record")
    B["var"] = Box("Variant", 1580, 940, 96)
    B["ch"] = Box("Choice", 1720, 940, 280, attrs=["- quality: good | ok | bad", "- effects: Map<String, Double>"], methods=["+ availability(state)"])

    gs = B["gs"]
    E = []
    E.append(edge([(gs.x + gs.w, gs.y + 110), B["sk"].left(-20)], start="diamond"))
    E.append(edge([B["sk"].right(-40), (B["card"].x, B["card"].y + 50)], end="arrow", dashed=True, label="creates", label_at=0.5, label_off=(0, -6)))
    E.append(edge([(B["sk"].x + B["sk"].w, B["dec"].y + 50), (B["dec"].x, B["dec"].y + 50)], start="diamond", mult=[(B["dec"].x - 20, B["dec"].y + 40, "*")]))
    E.append(edge([(gs.x, gs.y + 250), B["ty"].right(-30)], start="diamond"))
    E.append(edge([(gs.x + 140, gs.y + gs.h), B["hh"].top()], start="diamond"))
    E.append(edge([(gs.x + 300, gs.y + gs.h), B["inv"].top(-20)], start="diamond"))
    E.append(edge([(gs.x + gs.w - 10, gs.y + gs.h), B["lib"].top(-40)], start="diamond"))
    E.append(edge([(gs.x, gs.y + 70), B["spot"].right(-10)], end="arrow", dashed=True, label="uses", label_at=0.5, label_off=(0, -8)))
    E.append(edge([B["content"].right(-20), (B["spot"].x, B["spot"].y + B["spot"].h/2 - 20)], start="diamond", mult=[(B["spot"].x - 22, B["spot"].y + 36, "*")]))
    E.append(edge([B["ty"].bottom(), B["ws"].top(-20)], end="arrow"))
    E.append(edge([B["ty"].bottom(40), B["loc"].top(-40)], end="arrow"))
    E.append(edge([B["hh"].bottom(-10), B["mem"].top(-10)], start="diamond", mult=[(B["hh"].x + 124, B["hh"].y + B["hh"].h + 50, "1..*")]))
    E.append(edge([B["inv"].bottom(-30), B["item"].top(-20)], start="odiamond", mult=[(B["inv"].x + 112, B["inv"].y + B["inv"].h + 50, "*")]))
    E.append(edge([(B["inv"].x + B["inv"].w, B["inv"].y + B["inv"].h - 30), (B["ie"].x + 40, B["ie"].y)], end="arrow", dashed=True,
                  label="throws", label_at=0.3, label_off=(-34, 4)))
    E.append(edge([B["ie"].top(20), B["rte"].bottom(10)], end="tri"))
    E.append(bus(B["ie"].bottom(), [b.top() for b in eb], 905))
    E.append(edge([(B["lib"].x + B["lib"].w - 30, B["lib"].y + B["lib"].h), (B["ev"].x, B["ev"].y + 30)], start="diamond",
                  mult=[(B["ev"].x - 26, B["ev"].y + 14, "*")]))
    E.append(edge([B["ev"].top(40), B["cond"].bottom(-30)], end="arrow"))
    E.append(edge([(B["ev"].x + 60, B["ev"].y + B["ev"].h), B["var"].top(10)], start="diamond", mult=[(B["ev"].x + 40, B["ev"].y + B["ev"].h + 44, "*")]))
    E.append(edge([(B["ev"].x + 230, B["ev"].y + B["ev"].h), B["ch"].top(0)], start="diamond", mult=[(B["ev"].x + 214, B["ev"].y + B["ev"].h + 50, "0..4")]))
    E.append(edge([(B["ev"].x + B["ev"].w, B["rank"].y + 50), (B["rank"].x, B["rank"].y + 50)], start="diamond",
                  mult=[(B["rank"].x - 46, B["rank"].y + 36, "0..5")]))
    body = "\n".join(E) + "\n" + "\n".join(b.svg() for b in B.values())
    H = max(b.y + b.h for b in B.values()) + 30
    return page(2096, H, body)


if __name__ == "__main__":
    import sys, os
    out = sys.argv[1]
    for name, svg in (("class_diagram_app_scenes", figure_scenes()), ("class_diagram_models", figure_models())):
        open(os.path.join(out, name + ".svg"), "w", encoding="utf-8").write(svg)
        w = svg.split('width="')[1].split('"')[0]; h = svg.split('height="')[1].split('"')[0]
        open(os.path.join(out, name + ".html"), "w", encoding="utf-8").write(
            f'<!doctype html><html><head><meta charset="utf-8"><style>html,body{{margin:0;padding:0;background:#fff}}</style></head><body>{svg}</body></html>')
        print(name, w, h)
