package dev.nova;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

final class NovaHud {
    private static final int WHITE = 0xFFFFFFFF, ACCENT = 0xFF7DD3FC, BG = 0x90000000;

    private static final long START = System.currentTimeMillis();

    static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!NovaClient.hud || mc.player == null || mc.gui.hud.isHidden()) return;

        int y = 4;
        y = line(g, mc, "Nova" + (NovaClient.autoSprint ? " [Sprint]" : ""), y, ACCENT);
        y = line(g, mc, "FPS: " + mc.getFps(), y, WHITE);
        y = line(g, mc, String.format("XYZ: %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), y, WHITE);
        y = line(g, mc, "Facing: " + mc.player.getDirection().getName(), y, WHITE);

        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
            ItemStack item = mc.player.getItemBySlot(slot);
            if (item.isEmpty() || !item.isDamageableItem()) continue;
            int left = item.getMaxDamage() - item.getDamageValue();
            y = line(g, mc, item.getHoverName().getString() + ": " + left, y, WHITE);
        }

        long secs = (System.currentTimeMillis() - START) / 1000;
        y = line(g, mc, "Session: " + secs / 60 + "m " + secs % 60 + "s", y, WHITE);
        y = line(g, mc, "CPS: " + Extras.cps(mc), y, WHITE);
        if (!Extras.song.isEmpty()) y = line(g, mc, "Spotify: " + Extras.song, y, 0xFF1DB954);
        if (Extras.boost) y = line(g, mc, "FPS boost on", y, ACCENT);

        // Keystrokes, under the text
        y += 4;
        key(g, mc, mc.options.keyUp, "W", 26, y, 20);
        key(g, mc, mc.options.keyLeft, "A", 4, y + 22, 20);
        key(g, mc, mc.options.keyDown, "S", 26, y + 22, 20);
        key(g, mc, mc.options.keyRight, "D", 48, y + 22, 20);
        key(g, mc, mc.options.keyJump, "SPACE", 4, y + 44, 64);
    }

    private static int line(GuiGraphicsExtractor g, Minecraft mc, String s, int y, int color) {
        g.text(mc.font, s, 4, y, color, true);
        return y + 10;
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? ACCENT : BG);
        g.text(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, WHITE, true);
    }
}
