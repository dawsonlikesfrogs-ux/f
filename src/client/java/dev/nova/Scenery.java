package dev.nova;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Cherry trees, falling petals and the logo, all drawn with rectangles. */
final class Scenery {
    private static final int[] PINKS = {0xFFB83B78, 0xFFE05A9B, 0xFFFF86BE, 0xFFFFB7D5};
    private static final int BARK = 0xFF3B2430;

    static void draw(GuiGraphicsExtractor g, int width, int height, float ease) {
        tree(g, 30, height, 1, ease);
        tree(g, width - 30, height, -1, ease);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 36; i++) {
            double speed = 14 + (i * 7 % 13) * 2;
            int y = (int) ((now / 1000.0 * speed + i * 53) % (height + 10)) - 5;
            int x = (int) ((i * 97 % Math.max(1, width)) + Math.sin(now / 700.0 + i) * 9);
            int color = fade(PINKS[2 + i % 2], ease);
            g.fill(x, y, x + 3, y + 2, color);
            g.fill(x + 1, y + 2, x + 3, y + 3, color);
        }
    }

    // dir is 1 for a tree leaning right and -1 for one leaning left.
    private static void tree(GuiGraphicsExtractor g, int x, int ground, int dir, float ease) {
        int h = (int) (ground * 0.65), top = ground - h;
        int bark = fade(BARK, ease);
        for (int i = 0; i < h; i += 3) {
            int cx = x + dir * i * i / (h * 5), half = Math.max(2, 7 - i * 5 / h);
            g.fill(cx - half, ground - i - 3, cx + half, ground - i, bark);
        }
        for (int i = 0; i < 45; i += 3) {
            g.fill(x + dir * i - 2, top + 30 - i / 3, x + dir * i + 3, top + 34 - i / 3, bark);
        }
        for (int i = 0; i < 26; i++) {
            int cx = x + dir * ((i * 37 % 96) - 30);
            int cy = top + (i * 23 % 56) - 16;
            disc(g, cx, cy, 8 + i % 4 * 3, fade(PINKS[i % 4], ease));
        }
    }

    static void logo(GuiGraphicsExtractor g, int x, int y, float ease) {
        int[][] petals = {{0, -5}, {5, -1}, {3, 4}, {-3, 4}, {-5, -1}};
        for (int[] p : petals) disc(g, x + p[0], y + p[1], 3, fade(PINKS[2], ease));
        disc(g, x, y, 2, fade(0xFFFFFFFF, ease));
    }

    private static void disc(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(r * r - dy * dy + r);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private static int fade(int color, float amount) {
        int alpha = Math.round((color >>> 24) * amount);
        return (alpha << 24) | (color & 0xFFFFFF);
    }
}
