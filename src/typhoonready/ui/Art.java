package typhoonready.ui;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Code-drawn sprites: houses, family, items, hazards. No image files are needed.
 *
 * Each sprite is drawn in its own coordinate box (the same viewBox as the SVGs in
 * design/design_preview.html), scaled to the requested size, and cached.
 */
public final class Art {
    private Art() {
    }

    /** A sprite: its viewBox size and the code that draws it. */
    private record SpriteDef(int vw, int vh, Consumer<Pen> draw) {
    }

    private static double[][] pts(double... xy) {
        double[][] result = new double[xy.length / 2][];
        for (int i = 0; i < result.length; i++) {
            result[i] = new double[]{xy[2 * i], xy[2 * i + 1]};
        }
        return result;
    }

    // =========================================================================== houses & scenery
    private static void houseCoastal(Pen p) {
        for (int x : new int[]{40, 152, 96}) {
            p.rect(x, 95, 8, 55, "#8A5A2B");
        }
        p.rect(30, 58, 140, 42, "#C98A4B", 4);
        p.line(30, 70, 170, 70, "#A87240", 2);
        p.line(30, 84, 170, 84, "#A87240", 2);
        p.poly(pts(18, 62, 100, 14, 182, 62), "#D9B35B");
        double[][] beams = {{40, 56, 100, 22}, {160, 56, 100, 22}, {70, 58, 100, 34}, {130, 58, 100, 34}};
        for (double[] b : beams) {
            p.line(b[0], b[1], b[2], b[3], "#B8923F", 2);
        }
        p.rect(88, 70, 24, 30, "#8A5A2B", 2);
        p.framed(46, 68, 26, 18, "#BFE6FF", "#8A5A2B", 3);
        p.framed(128, 68, 26, 18, "#BFE6FF", "#8A5A2B", 3);
        p.rect(82, 100, 36, 5, "#8A5A2B");
        int[][] steps = {{90, 106, 20}, {92, 116, 16}, {94, 126, 12}};
        for (int[] s : steps) {
            p.rect(s[0], s[1], s[2], 4, "#8A5A2B");
        }
    }

    private static void houseRow(Pen p) {
        p.rect(22, 50, 156, 100, "#A9B8C9", 4);
        p.rect(22, 50, 78, 100, "#B9C6D4");
        p.poly(pts(14, 54, 100, 24, 186, 54), "#7F8EA3");
        int[][] ribs = {{40, 48, 34}, {70, 40, 28}, {130, 40, 28}, {160, 48, 34}};
        for (int[] r : ribs) {
            p.line(r[0], r[1], r[0], r[2], "#6B7A90", 2);
        }
        p.framed(40, 70, 34, 26, "#BFE6FF", "#5B6B80", 3, 3);
        p.line(57, 70, 57, 96, "#5B6B80", 3);
        p.framed(126, 70, 34, 26, "#BFE6FF", "#5B6B80", 3, 3);
        p.rect(86, 104, 28, 46, "#E5484D", 3);
        p.circle(108, 128, 2.5, "#FFC93C");
        p.rect(22, 146, 156, 4, "#6B7A90");
    }

    private static void houseHill(Pen p) {
        p.path("M0 160 L0 120 Q60 90 120 92 Q170 94 200 70 L200 160 Z", "#7BC74D");
        p.path("M0 160 L0 140 Q80 118 200 108 L200 160 Z", "#B7804A");
        p.rect(64, 56, 82, 44, "#F4E1C1", 4);
        p.poly(pts(54, 60, 105, 26, 156, 60), "#3F7F6A");
        p.rect(96, 72, 18, 28, "#8A5A2B", 2);
        p.framed(72, 66, 18, 14, "#BFE6FF", "#8A5A2B", 2.5);
        p.framed(122, 66, 18, 14, "#BFE6FF", "#8A5A2B", 2.5);
        double[][] rocks = {{30, 130, 5}, {168, 116, 6}, {150, 128, 4}};
        for (double[] r : rocks) {
            p.circle(r[0], r[1], r[2], "#8A6A4A");
        }
    }

    private static void palm(Pen p) {
        p.spath("M58 158 Q50 100 64 52", "#8A5A2B", 10);
        String[] leaves = {"M64 52 Q30 30 6 52 Q34 40 64 56 Z", "M64 52 Q98 30 116 54 Q90 40 64 56 Z",
                "M64 50 Q50 14 22 12 Q48 26 62 54 Z", "M64 50 Q80 14 108 16 Q82 28 66 54 Z",
                "M64 52 Q62 20 66 4 Q72 24 66 54 Z"};
        for (String d : leaves) {
            p.path(d, "#3DBE6E");
        }
        p.circle(60, 58, 5, "#8A5A2B");
        p.circle(69, 58, 5, "#8A5A2B");
    }

    /** Leaning tree for the hazard hunt (viewBox 120x160). */
    private static void tree(Pen p) {
        p.spath("M30 158 Q44 110 78 60", "#8A5A2B", 12);
        double[][] crowns = {{80, 50, 30}, {56, 44, 22}, {100, 66, 22}, {84, 22, 20}};
        for (double[] c : crowns) {
            p.circle(c[0], c[1], c[2], "#3F9E5A");
        }
        p.path("M10 160 L20 146 L34 152 L46 144 L56 160 Z", "#8A6A4A");
    }

    // =========================================================================== people
    private static void face(Pen p, double cx, double cy, double sx, double mouth, double eye) {
        p.circle(cx - sx, cy, eye, "#1F2937");
        p.circle(cx + sx, cy, eye, "#1F2937");
        p.spath("M" + (cx - sx) + " " + (cy + mouth) + " Q" + cx + " " + (cy + mouth + 5) + " " + (cx + sx) + " "
                + (cy + mouth), "#1F2937", 2);
    }

    private static void face(Pen p, double cx, double cy) {
        face(p, cx, cy, 6, 7, 2.2);
    }

    private static void nanay(Pen p) {
        p.path("M22 112 L26 64 Q40 54 54 64 L58 112 Z", "#E5484D");
        p.circle(40, 38, 18, "#F1C27D");
        p.path("M22 38 Q20 16 40 16 Q60 16 58 38 Q56 26 40 26 Q26 26 22 38 Z", "#2B1B10");
        p.spath("M22 36 Q18 60 26 66", "#2B1B10", 6);
        face(p, 40, 40);
    }

    private static void tatay(Pen p) {
        p.rect(24, 60, 32, 34, "#4C7BF4", 8);
        p.rect(26, 92, 12, 22, "#2E4A7D", 3);
        p.rect(42, 92, 12, 22, "#2E4A7D", 3);
        p.circle(40, 38, 18, "#C68642");
        p.path("M23 34 Q24 18 40 18 Q56 18 57 34 Q50 26 40 27 Q30 26 23 34 Z", "#1A1A1A");
        face(p, 40, 40);
    }

    private static void lola(Pen p) {
        p.path("M22 112 L26 66 Q40 56 54 66 L58 112 Z", "#9B6BD6");
        double[][] dots = {{34, 80}, {46, 92}, {36, 102}};
        for (double[] d : dots) {
            p.circle(d[0], d[1], 3, "#C9AEEA");
        }
        p.line(62, 70, 66, 114, "#8A5A2B", 4);
        p.spath("M62 70 Q62 62 56 64", "#8A5A2B", 4);
        p.circle(40, 40, 17, "#E0AC69");
        p.circle(40, 18, 8, "#D1D5DB");
        p.path("M23 40 Q22 22 40 22 Q58 22 57 40 Q54 30 40 30 Q26 30 23 40 Z", "#D1D5DB");
        p.circle(33, 42, 5, "#1F2937", 1.6);
        p.circle(47, 42, 5, "#1F2937", 1.6);
        p.line(38, 42, 42, 42, "#1F2937", 1.6);
        p.spath("M35 50 Q40 54 45 50", "#1F2937", 2);
    }

    private static void baby(Pen p) {
        p.ellipse(40, 94, 22, 18, "#FFD43B");
        p.circle(40, 64, 16, "#F1C27D");
        p.spath("M36 50 Q40 44 44 50", "#2B1B10", 2.5);
        p.circle(34, 65, 2, "#1F2937");
        p.circle(46, 65, 2, "#1F2937");
        p.circle(31, 71, 3, "#F7B5B5");
        p.circle(49, 71, 3, "#F7B5B5");
        p.framed(62, 76, 9, 18, "#FFFFFF", "#9CA3AF", 1.5, 4);
        p.rect(64, 72, 5, 5, "#F5A623", 2);
    }

    private static void dog(Pen p) {
        p.ellipse(40, 92, 24, 14, "#C98A4B");
        p.rect(20, 96, 7, 16, "#C98A4B", 3);
        p.rect(52, 96, 7, 16, "#C98A4B", 3);
        p.spath("M64 86 Q76 76 72 70", "#C98A4B", 6);
        p.circle(26, 72, 14, "#C98A4B");
        p.ellipse(15, 64, 5, 10, "#8A5A2B");
        p.ellipse(37, 64, 5, 10, "#8A5A2B");
        p.circle(22, 72, 2, "#1F2937");
        p.circle(31, 72, 2, "#1F2937");
        p.ellipse(26, 79, 4, 3, "#1F2937");
        p.rect(18, 84, 18, 4, "#E5484D", 2);
    }

    private static void pwd(Pen p) {
        p.circle(40, 98, 18, "#4B5563", 5);
        p.circle(40, 98, 3, "#4B5563");
        p.rect(28, 56, 24, 30, "#3DBE6E", 8);
        p.stroke(pts(30, 84, 56, 86, 60, 104), "#2E4A7D", 9);
        p.line(24, 60, 24, 92, "#4B5563", 4);
        p.circle(40, 36, 16, "#E0AC69");
        p.path("M24 34 Q26 18 40 18 Q54 18 56 34 Q48 26 40 26 Q30 26 24 34 Z", "#3B2414");
        face(p, 40, 38, 5, 6, 2);
    }

    // =========================================================================== items (64x64)
    private static void water(Pen p) {
        p.rect(20, 14, 24, 44, "#5BB8F5", 8);
        p.rect(26, 6, 12, 9, "#2E4A7D", 2);
        p.rect(20, 28, 24, 12, "#E6F4FF");
        p.spath("M28 50 Q32 44 36 50", "#D5EEFF", 2.5);
    }

    private static void food(Pen p) {
        p.rect(12, 20, 22, 34, "#E5484D", 4);
        p.ellipse(23, 20, 11, 4, "#C7CED8");
        p.rect(12, 30, 22, 12, "#FFF8EC");
        p.rect(32, 28, 22, 26, "#F5A623", 4);
        p.ellipse(43, 28, 11, 4, "#C7CED8");
        p.rect(32, 36, 22, 9, "#FFF8EC");
    }

    private static void meds(Pen p) {
        p.framed(14, 16, 36, 40, "#FFFFFF", "#9B6BD6", 4, 6);
        p.rect(18, 8, 28, 10, "#9B6BD6", 3);
        p.rect(28, 26, 8, 22, "#9B6BD6", 2);
        p.rect(21, 33, 22, 8, "#9B6BD6", 2);
    }

    private static void flashlight(Pen p) {
        p.poly(pts(40, 14, 58, 6, 58, 34, 40, 26), "#FFE58A");
        p.rect(8, 12, 34, 16, "#4B5563", 5);
        p.rect(36, 10, 8, 20, "#1F2937", 3);
        p.rect(14, 16, 8, 8, "#E5484D", 2);
    }

    private static void batteries(Pen p) {
        for (int x : new int[]{10, 34}) {
            p.rect(x, 22, 16, 32, "#2E4A7D", 3);
            p.rect(x + 4, 18, 8, 5, "#C7CED8", 1);
            p.rect(x, 22, 16, 12, "#FFC93C", 3);
        }
    }

    private static void radio(Pen p) {
        p.line(44, 20, 54, 4, "#4B5563", 3);
        p.rect(6, 20, 52, 34, "#F5A623", 7);
        p.circle(22, 37, 10, "#1F2937");
        p.circle(22, 37, 4, "#4B5563");
        p.rect(36, 28, 16, 7, "#BFE6FF", 2);
        p.circle(40, 44, 3, "#1F2937");
        p.circle(49, 44, 3, "#1F2937");
    }

    private static void firstaid(Pen p) {
        p.rect(22, 10, 20, 10, "#B91C1C", 3, 4);
        p.rect(6, 18, 52, 38, "#E5484D", 7);
        p.rect(28, 26, 8, 22, "#FFFFFF", 2);
        p.rect(21, 33, 22, 8, "#FFFFFF", 2);
    }

    private static void powerbank(Pen p) {
        p.rect(16, 6, 32, 52, "#1F2937", 7);
        p.rect(20, 12, 24, 34, "#3DBE6E", 3);
        p.poly(pts(34, 16, 26, 30, 32, 30, 29, 42, 38, 26, 32, 26), "#FFFFFF");
        p.circle(32, 52, 2.5, "#9CA3AF");
    }

    private static void docs(Pen p) {
        p.framed(6, 10, 52, 46, "#D9EEFB", "#5BB8F5", 3, 5);
        p.rect(6, 10, 52, 7, "#5BB8F5");
        p.rect(22, 22, 26, 30, "#FFF8EC", 2);
        p.rect(22, 22, 26, 30, "#9CA3AF", 2, 1);
        int[][] rows = {{30, 44}, {36, 44}, {42, 38}};
        for (int[] r : rows) {
            p.line(26, r[0], r[1], r[0], "#9CA3AF", 2);
        }
    }

    private static void whistle(Pen p) {
        p.path("M10 26 L40 26 Q54 26 54 40 Q54 54 40 54 Q26 54 26 40 L26 34 L10 34 Z", "#FF8C1A");
        p.circle(40, 40, 5, "#B45309");
        double[][] marks = {{48, 14, 52, 8}, {54, 20, 60, 18}, {42, 12, 42, 5}};
        for (double[] m : marks) {
            p.line(m[0], m[1], m[2], m[3], "#FF8C1A", 3);
        }
    }

    private static void hygiene(Pen p) {
        p.rect(10, 30, 26, 24, "#BFE6FF", 8);
        p.rect(18, 24, 10, 8, "#5BB8F5");
        p.rect(16, 18, 16, 7, "#2E4A7D", 2);
        p.rect(38, 20, 16, 34, "#F49A9A", 5);
        p.circle(46, 14, 5, "#D5EEFF");
    }

    private static void milk(Pen p) {
        p.framed(12, 16, 26, 40, "#FFFFFF", "#5BB8F5", 3, 5);
        p.rect(12, 26, 26, 14, "#5BB8F5");
        p.framed(40, 26, 16, 30, "#FFFFFF", "#9CA3AF", 2, 7);
        p.rect(44, 18, 8, 9, "#F5A623", 3);
    }

    private static void petfood(Pen p) {
        p.poly(pts(8, 34, 56, 34, 50, 54, 14, 54), "#E5484D");
        p.ellipse(32, 34, 24, 5, "#8A5A2B");
        double[][] kibble = {{24, 31}, {32, 29}, {40, 31}};
        for (double[] k : kibble) {
            p.circle(k[0], k[1], 3, "#B7804A");
        }
        p.circle(32, 44, 3, "#FFFFFF");
        p.circle(26, 40, 1.8, "#FFFFFF");
        p.circle(38, 40, 1.8, "#FFFFFF");
    }

    private static void rope(Pen p) {
        p.ellipse(32, 34, 22, 18, "#C98A4B", 7);
        p.ellipse(32, 34, 12, 9, "#C98A4B", 5);
        p.spath("M50 44 Q58 54 52 60", "#C98A4B", 5);
    }

    private static void tarp(Pen p) {
        p.path("M6 20 Q32 10 58 20 L54 52 Q32 44 10 52 Z", "#4C7BF4");
        double[][] holes = {{11, 22}, {53, 22}, {14, 49}, {50, 49}};
        for (double[] h : holes) {
            p.circle(h[0], h[1], 2.5, "#FFFFFF");
        }
        p.spath("M20 30 Q32 26 44 30", "#9DB6F8", 2);
    }

    private static void plywood(Pen p) {
        p.poly(pts(6, 16, 48, 9, 54, 49, 12, 56), "#D9B35B");
        p.rect(12, 14, 44, 40, "#E8C77A", 2);
        for (String d : new String[]{"M16 24 Q34 20 52 26", "M16 36 Q34 32 52 38", "M16 46 Q30 44 52 48"}) {
            p.spath(d, "#C9A24F", 2);
        }
        double[][] nails = {{17, 18}, {51, 18}, {17, 50}, {51, 50}};
        for (double[] n : nails) {
            p.circle(n[0], n[1], 2, "#6B7280");
        }
    }

    private static void candles(Pen p) {
        p.rect(14, 24, 12, 32, "#FFF4D6", 3);
        p.rect(36, 30, 12, 26, "#FFF4D6", 3);
        p.ellipse(20, 16, 4, 7, "#FF8C1A");
        p.ellipse(20, 18, 2, 4, "#FFD43B");
        p.ellipse(42, 22, 4, 7, "#FF8C1A");
        p.ellipse(42, 24, 2, 4, "#FFD43B");
        p.rect(8, 54, 48, 5, "#9CA3AF", 2);
    }

    private static void junk(Pen p) {
        p.poly(pts(8, 14, 34, 10, 36, 56, 10, 58), "#E5484D");
        p.ellipse(22, 34, 9, 10, "#FFD43B");
        p.rect(40, 22, 16, 34, "#3B82F6", 4);
        p.ellipse(48, 22, 8, 3, "#C7CED8");
        p.rect(40, 34, 16, 6, "#FFFFFF");
    }

    // =========================================================================== hazards (64x64)
    // Hazards and their harmless look-alikes are drawn in the same style on purpose, so the hazard
    // check can't be solved by spotting warning icons. The player has to look closely and read.
    private static void post(Pen p) {
        p.rect(10, 4, 6, 56, "#8A5A2B");
        p.rect(4, 10, 24, 5, "#8A5A2B");
        p.rect(6, 6, 3, 5, "#D1D5DB");
        p.rect(22, 6, 3, 5, "#D1D5DB");
    }

    private static void hWire(Pen p) {
        post(p);
        p.spath("M24 12 Q34 26 38 48 Q40 58 58 60", "#1F2937", 3);
        p.circle(58, 60, 2, "#1F2937");
    }

    private static void sCable(Pen p) {
        post(p);
        p.spath("M24 12 Q44 22 64 16", "#1F2937", 3);
        p.rect(22, 10, 5, 5, "#6B7280");
    }

    private static void hFlood(Pen p) {
        p.ellipse(32, 46, 30, 14, "#8B7355");
        p.spath("M10 44 Q18 40 26 44 Q34 48 42 44 Q50 40 56 44", "#A88B66", 2);
        p.spath("M16 52 Q24 48 32 52 Q40 56 48 52", "#A88B66", 2);
        p.ellipse(44, 40, 3, 1.5, "#6B5A43");
    }

    private static void sPuddle(Pen p) {
        p.rect(0, 30, 64, 30, "#A9B0B8", 4);
        p.line(0, 45, 64, 45, "#959DA6", 1);
        p.line(32, 30, 32, 60, "#959DA6", 1);
        p.ellipse(28, 46, 22, 9, "#BFE6FF");
        p.ellipse(28, 46, 22, 9, "#8FC7EA", 1);
        p.rect(50, 40, 12, 12, "#4B5563", 2);
        for (int i = 0; i < 3; i++) {
            p.line(52 + i * 4, 41, 52 + i * 4, 51, "#9CA3AF", 1);
        }
    }

    private static void hDebris(Pen p) {
        p.poly(pts(6, 22, 40, 10, 44, 22, 10, 34), "#7F8EA3");
        double[][] ribs = {{14, 19, 18, 31}, {24, 15, 28, 27}, {34, 12, 38, 24}};
        for (double[] r : ribs) {
            p.line(r[0], r[1], r[2], r[3], "#5B6B80", 2);
        }
        p.poly(pts(34, 34, 56, 44, 52, 52, 30, 42), "#7F8EA3");
        p.line(44, 36, 46, 28, "#6B7280", 2);
        p.line(20, 24, 21, 16, "#6B7280", 2);
        p.spath("M6 50 Q20 44 30 52", "#9CA3AF", 3);
    }

    private static void sSheets(Pen p) {
        for (int i = 0; i < 4; i++) {
            p.rect(6, 22 + i * 7, 46, 6, i % 2 == 0 ? "#7F8EA3" : "#8C9AAE", 1);
            for (int k = 0; k < 4; k++) {
                p.line(12 + k * 11, 22 + i * 7, 12 + k * 11, 28 + i * 7, "#5B6B80", 1);
            }
        }
        p.line(18, 20, 18, 52, "#C98A4B", 3);
        p.line(40, 20, 40, 52, "#C98A4B", 3);
        p.rect(52, 42, 10, 14, "#9CA3AF", 2);
        p.rect(52, 42, 10, 3, "#6B7280");
    }

    private static void hTire(Pen p) {
        p.ellipse(32, 40, 28, 16, "#1F2937");
        p.ellipse(32, 38, 16, 8, "#4B6B80");
        p.ellipse(28, 37, 5, 2, "#7FA9C6");
        p.ellipse(32, 38, 16, 8, "#374151", 2);
    }

    private static void sPlanter(Pen p) {
        p.ellipse(32, 40, 28, 16, "#1F2937");
        p.ellipse(32, 38, 16, 8, "#6B4A2B");
        double[][] leaves = {{22, 30}, {30, 26}, {38, 29}, {44, 33}, {26, 34}};
        for (double[] l : leaves) {
            p.ellipse(l[0], l[1], 5, 3, "#3F9E5A");
            p.line(l[0], l[1] + 2, l[0], l[1] + 8, "#2F7D45", 1);
        }
    }

    private static void drum(Pen p) {
        p.rect(14, 14, 36, 46, "#2F6FB3", 4);
        p.line(14, 28, 50, 28, "#24578D", 2);
        p.line(14, 46, 50, 46, "#24578D", 2);
    }

    private static void hDrum(Pen p) {
        drum(p);
        p.ellipse(32, 14, 18, 5, "#24578D");
        p.ellipse(32, 14, 15, 3.5, "#5A8AA8");
        p.spath("M24 14 Q25 12 26 14 Q27 16 28 14", "#1F2937", 1);
        p.spath("M34 13 Q35 11 36 13 Q37 15 38 13", "#1F2937", 1);
        p.ellipse(56, 56, 7, 3, "#24578D");
    }

    private static void sDrum(Pen p) {
        drum(p);
        p.ellipse(32, 14, 19, 5, "#1E4F80");
        p.rect(29, 7, 6, 4, "#1E4F80", 1);
        p.line(52, 20, 56, 28, "#6B7280", 1);
        p.rect(52, 28, 8, 8, "#E5E7EB", 2);
    }

    private static void hSlide(Pen p) {
        p.path("M0 64 L0 18 Q20 14 34 30 Q48 44 64 46 L64 64 Z", "#B7804A");
        p.spath("M0 18 Q20 14 34 30", "#7BC74D", 5);
        double[][] rocks = {{40, 48, 5}, {52, 54, 4}, {30, 42, 3}};
        for (double[] r : rocks) {
            p.circle(r[0], r[1], r[2], "#8A6A4A");
        }
        p.line(18, 30, 24, 38, "#8A5A2B", 2);
        p.line(28, 26, 36, 36, "#8A5A2B", 2);
    }

    private static void sGabion(Pen p) {
        p.rect(4, 28, 56, 32, "#9CA3AF", 2);
        double[][] rocks = {{12, 36}, {24, 34}, {36, 37}, {48, 35}, {16, 48}, {30, 50}, {44, 47}, {54, 52}};
        for (double[] r : rocks) {
            p.circle(r[0], r[1], 5, "#6B7280");
        }
        for (int i = 0; i <= 4; i++) {
            p.line(4 + i * 14, 28, 4 + i * 14, 60, "#4B5563", 1);
        }
        p.line(4, 44, 60, 44, "#4B5563", 1);
        p.spath("M4 28 Q20 22 34 27 Q48 22 60 28", "#7BC74D", 4);
    }

    private static void hCrack(Pen p) {
        p.rect(4, 4, 56, 56, "#A9B8C9", 4);
        p.rect(8, 8, 18, 16, "#7F8EA3", 2);
        p.stroke(pts(26, 24, 32, 32, 30, 38, 40, 46, 44, 58), "#374151", 2);
    }

    private static void sWall(Pen p) {
        p.rect(4, 4, 56, 56, "#A9B8C9", 4);
        p.rect(8, 8, 18, 16, "#7F8EA3", 2);
        p.stroke(pts(36, 14, 40, 20, 46, 18), "#7F8EA3", 1);
        p.stroke(pts(40, 20, 38, 28, 44, 32), "#7F8EA3", 1);
        p.stroke(pts(38, 28, 32, 30), "#7F8EA3", 1);
        p.stroke(pts(44, 32, 50, 30, 52, 36), "#7F8EA3", 1);
    }

    private static void sTree(Pen p) {
        p.line(32, 62, 32, 24, "#8A5A2B", 4);
        p.line(40, 62, 40, 30, "#C9A86A", 2);
        p.line(32, 40, 40, 40, "#C98A4B", 2);
        p.circle(32, 20, 11, "#3F9E5A");
        p.circle(24, 26, 7, "#3F9E5A");
        p.circle(40, 26, 7, "#4FAE6A");
        p.ellipse(32, 62, 12, 2, "#7B5A3A");
    }

    // =========================================================================== registry & cache
    private static final Map<String, SpriteDef> SPRITES = new LinkedHashMap<>();

    private static void add(String name, int vw, int vh, Consumer<Pen> draw) {
        SPRITES.put(name, new SpriteDef(vw, vh, draw));
    }

    static {
        add("house-coastal", 200, 160, Art::houseCoastal);
        add("house-riverside", 200, 160, Art::houseRow);
        add("house-hillside", 200, 160, Art::houseHill);
        add("palm", 120, 160, Art::palm);
        add("tree", 120, 160, Art::tree);
        add("nanay", 80, 120, Art::nanay);
        add("tatay", 80, 120, Art::tatay);
        add("lola", 80, 120, Art::lola);
        add("baby", 80, 120, Art::baby);
        add("dog", 80, 120, Art::dog);
        add("pwd", 80, 120, Art::pwd);
        add("water", 64, 64, Art::water);
        add("food", 64, 64, Art::food);
        add("meds", 64, 64, Art::meds);
        add("flashlight", 64, 64, Art::flashlight);
        add("batteries", 64, 64, Art::batteries);
        add("radio", 64, 64, Art::radio);
        add("firstaid", 64, 64, Art::firstaid);
        add("powerbank", 64, 64, Art::powerbank);
        add("docs", 64, 64, Art::docs);
        add("whistle", 64, 64, Art::whistle);
        add("hygiene", 64, 64, Art::hygiene);
        add("milk", 64, 64, Art::milk);
        add("petfood", 64, 64, Art::petfood);
        add("rope", 64, 64, Art::rope);
        add("tarp", 64, 64, Art::tarp);
        add("plywood", 64, 64, Art::plywood);
        add("candles", 64, 64, Art::candles);
        add("junk", 64, 64, Art::junk);
        add("h-wire", 64, 64, Art::hWire);
        add("h-flood", 64, 64, Art::hFlood);
        add("h-debris", 64, 64, Art::hDebris);
        add("h-slide", 64, 64, Art::hSlide);
        add("h-tire", 64, 64, Art::hTire);
        add("h-crack", 64, 64, Art::hCrack);
        add("h-drum", 64, 64, Art::hDrum);
        add("s-cable", 64, 64, Art::sCable);
        add("s-puddle", 64, 64, Art::sPuddle);
        add("s-sheets", 64, 64, Art::sSheets);
        add("s-planter", 64, 64, Art::sPlanter);
        add("s-drum", 64, 64, Art::sDrum);
        add("s-gabion", 64, 64, Art::sGabion);
        add("s-wall", 64, 64, Art::sWall);
        add("s-tree", 64, 64, Art::sTree);
    }

    private static final Map<String, Image> CACHE = new HashMap<>();
    private static final SnapshotParameters SNAPSHOT = new SnapshotParameters();

    static {
        SNAPSHOT.setFill(Color.TRANSPARENT);
    }

    /** Height of a sprite drawn at this width, keeping its aspect ratio. */
    public static int heightFor(String name, int width) {
        SpriteDef def = SPRITES.get(name);
        return (int) Math.rint(width * (double) def.vh() / def.vw());
    }

    /**
     * Get a cached sprite scaled to width x height (height <= 0 keeps the aspect ratio).
     * The sprite is drawn once on an off-screen Canvas and saved as an Image with Canvas.snapshot().
     */
    public static Image sprite(String name, int width, int height) {
        SpriteDef def = SPRITES.get(name);
        if (def == null) {
            throw new IllegalArgumentException("Unknown sprite: " + name);
        }
        int h = height > 0 ? height : heightFor(name, width);
        String key = name + "@" + width + "x" + h;
        Image cached = CACHE.get(key);
        if (cached == null) {
            Canvas canvas = new Canvas(Math.max(1, width), Math.max(1, h));
            GraphicsContext g = canvas.getGraphicsContext2D();
            Draw.applyQuality(g);
            g.scale(width / (double) def.vw(), h / (double) def.vh());
            def.draw().accept(new Pen(g));
            cached = canvas.snapshot(SNAPSHOT, null);
            CACHE.put(key, cached);
        }
        return cached;
    }

    public static Image sprite(String name, int width) {
        return sprite(name, width, 0);
    }

    /**
     * Draw a sprite. The anchor point (e.g. "midbottom") is placed at (x, y). angle is in degrees,
     * counter-clockwise, and alpha is 0-255. Returns the rectangle covered.
     */
    public static Rect blit(GraphicsContext g, String name, int x, int y, int width, int height, String anchor,
                            double angle, int alpha) {
        Image img = sprite(name, width, height);
        int iw = (int) img.getWidth();
        int ih = (int) img.getHeight();
        double rad = Math.toRadians(angle);
        final int bw = angle == 0 ? iw
                : (int) Math.ceil(Math.abs(iw * Math.cos(rad)) + Math.abs(ih * Math.sin(rad)));
        final int bh = angle == 0 ? ih
                : (int) Math.ceil(Math.abs(iw * Math.sin(rad)) + Math.abs(ih * Math.cos(rad)));
        Rect rect = Rect.anchored(anchor, x, y, bw, bh);
        Draw.withOpacity(g, alpha, () -> {
            if (angle == 0) {
                g.drawImage(img, rect.x, rect.y);
            } else {
                // JavaFX rotates clockwise for positive degrees (y points down), so negate the angle.
                g.save();
                g.translate(rect.x + bw / 2.0, rect.y + bh / 2.0);
                g.rotate(-angle);
                g.drawImage(img, -iw / 2.0, -ih / 2.0);
                g.restore();
            }
        });
        return rect;
    }

    public static Rect blit(GraphicsContext g, String name, int x, int y, int width, String anchor) {
        return blit(g, name, x, y, width, 0, anchor, 0, 255);
    }

    public static Rect blit(GraphicsContext g, String name, int x, int y, int width, String anchor, int alpha) {
        return blit(g, name, x, y, width, 0, anchor, 0, alpha);
    }

    public static Rect blit(GraphicsContext g, String name, int x, int y, int width) {
        return blit(g, name, x, y, width, 0, "topleft", 0, 255);
    }

    public static void signalBadge(GraphicsContext g, Rect rect, int level, Color color, boolean small) {
        Draw.fillRect(g, color, rect, 10);
        if (small) {
            Draw.text(g, "TCWS " + level, rect.centerX(), rect.centerY(), 17, Color.WHITE, true, "center");
        } else {
            Draw.text(g, String.valueOf(level), rect.centerX(), rect.centerY(), (int) (rect.h * 0.6), Color.WHITE, true,
                    "center");
        }
    }

    /** Spinning spiral, used for the title and the results screen. */
    public static void typhoonSymbol(GraphicsContext g, int cx, int cy, int radius, double angle, Color color) {
        for (int arm = 0; arm < 2; arm++) {
            double[][] p = new double[40][];
            for (int i = 0; i < 40; i++) {
                double t = i / 39.0;
                double a = angle + arm * Math.PI + t * 2.6;
                double r = radius * (0.25 + 0.75 * t);
                p[i] = new double[]{cx + Math.cos(a) * r, cy + Math.sin(a) * r};
            }
            Draw.lines(g, color, p, Math.max(3, radius / 7));
        }
        Draw.fillCircle(g, color, cx, cy, Math.max(4, radius / 3.2));
    }
}
