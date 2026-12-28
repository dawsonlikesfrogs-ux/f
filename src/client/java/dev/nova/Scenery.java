package dev.nova;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/** Cherry trees, falling petals and the logo, all drawn with rectangles. */
final class Scenery {
    private static final int[] PINKS = {0xFFB83B78, 0xFFE05A9B, 0xFFFF86BE, 0xFFFFB7D5};

    private static final Identifier LEFT = Identifier.fromNamespaceAndPath("nova", "textures/tree_left.png");
    private static final Identifier RIGHT = Identifier.fromNamespaceAndPath("nova", "textures/tree_right.png");

    static void draw(GuiGraphicsExtractor g, int width, int height, float ease) {
        // Each tree is one picture, so it costs almost nothing to draw.
        int h = (int) (height * 0.8f), w = h * 640 / 1040;
        int slide = Math.round((1 - ease) * w / 3);
        g.blit(GuiPipeline.TEXTURED, LEFT, -slide, height - h, 0, 0, w, h, w, h);
        g.blit(GuiPipeline.TEXTURED, RIGHT, width - w + slide, height - h, 0, 0, w, h, w, h);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 24; i++) {
            double speed = 14 + (i * 7 % 13) * 2;
            int y = (int) ((now / 1000.0 * speed + i * 53) % (height + 10)) - 5;
            int x = (int) ((i * 97 % Math.max(1, width)) + Math.sin(now / 700.0 + i) * 9);
            g.fill(x, y, x + 2, y + 2, fade(PINKS[2 + i % 2], ease));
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
