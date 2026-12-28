package dev.nova;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Cherry trees, falling petals and the logo, all drawn with rectangles. */
final class Scenery {
    private static final int[] PINKS = {0xFFB83B78, 0xFFE05A9B, 0xFFFF86BE, 0xFFFFB7D5};
    private static final int BARK = 0xFF3B2430;

    static void draw(GuiGraphicsExtractor g, int width, int height, float ease) {
        // Draw in real screen pixels, not chunky GUI pixels.
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        int w = (int) (width * scale), h = (int) (height * scale);
        g.pose().pushMatrix();
        g.pose().scale(1f / scale, 1f / scale);
        float u = h / 1440f;
        Random left = new Random(7), right = new Random(21);
        branch(g, left, w * 0.035f, h, -1.48f, h * 0.27f, 46 * u, 6, u, ease);
        branch(g, right, w * 0.965f, h, -1.66f, h * 0.27f, 46 * u, 6, u, ease);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 60; i++) {
            double speed = (50 + i * 7 % 13 * 9) * u;
            float y = (float) ((now / 1000.0 * speed + i * 211 * u) % (h + 20)) - 10;
            float x = (float) (i * 397 % Math.max(1, w) + Math.sin(now / 700.0 + i) * 35 * u);
            int color = fade(PINKS[2 + i % 2], ease);
            int r = Math.max(2, (int) ((4 + i % 3) * u));
            g.fill((int) x, (int) y, (int) x + r * 2, (int) y + r, color);
            g.fill((int) x + r / 2, (int) y + r, (int) x + r * 2, (int) y + r * 2, color);
        }
        g.pose().popMatrix();
    }

    private static void branch(GuiGraphicsExtractor g, Random rnd, float x, float y, float angle,
                               float length, float thick, int depth, float u, float ease) {
        float bend = (rnd.nextFloat() - 0.5f) * 0.5f;
        int steps = Math.max(4, (int) (length / Math.max(2f, thick * 0.25f)));
        for (int i = 0; i < steps; i++) {
            float t = i / (float) steps;
            float a = angle + bend * t;
            x += (float) Math.cos(a) * length / steps;
            y += (float) Math.sin(a) * length / steps;
            int half = Math.max(1, (int) (thick * (1 - t * 0.35f) / 2));
            g.fill((int) x - half, (int) y - half, (int) x + half, (int) y + half, fade(BARK, ease));
            g.fill((int) x - half, (int) y - half, (int) x - half / 2, (int) y + half, fade(0xFF5A3947, ease));
        }
        if (depth <= 3) {
            int count = depth == 1 ? 40 : 12;
            for (int i = 0; i < count; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, d = Math.sqrt(rnd.nextDouble()) * 75 * u;
                blossom(g, (int) (x + Math.cos(a) * d), (int) (y + Math.sin(a) * d * 0.7),
                        Math.max(2, (int) ((3 + rnd.nextInt(3)) * u)), PINKS[rnd.nextInt(4)], ease);
            }
        }
        if (depth == 1) return;
        float end = angle + bend;
        // Pull branches back toward upright so the crown stays balanced.
        float pull = (-1.57f - end) * 0.25f;
        for (int side = -1; side <= 1; side += 2) {
            float next = end + pull + side * (0.35f + rnd.nextFloat() * 0.4f);
            branch(g, rnd, x, y, next, length * (0.7f + rnd.nextFloat() * 0.12f),
                    thick * 0.62f, depth - 1, u, ease);
        }
    }

    private static void blossom(GuiGraphicsExtractor g, int x, int y, int r, int rgb, float ease) {
        int color = fade(rgb, ease);
        g.fill(x - r, y - r * 3, x + r, y - r, color);
        g.fill(x - r * 3, y - r, x - r, y + r, color);
        g.fill(x + r, y - r, x + r * 3, y + r, color);
        g.fill(x - r * 2, y + r, x, y + r * 3, color);
        g.fill(x, y + r, x + r * 2, y + r * 3, color);
        g.fill(x - r, y - r, x + r, y + r, fade(0xFFFFF0B8, ease));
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
