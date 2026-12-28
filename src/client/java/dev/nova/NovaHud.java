package dev.nova;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

final class NovaHud {
    private static final int WHITE = 0xFFFFFFFF, ACCENT = 0xFF7DD3FC, BG = 0x90000000;
    private static final int[] TEXT = {1, 0, 2, 3, 4};
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");

    private static final long START = System.currentTimeMillis();

    static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        int cps = Extras.cps(mc);
        if (!Opt.HUD.on() || mc.player == null || mc.gui.hud.isHidden()) return;

        int y = 4;
        y = line(g, mc, "Nova  (Right Shift = menu)", y, ACCENT);
        if (Opt.FPS.on()) y = line(g, mc, "FPS: " + mc.getFps(), y);
        if (Opt.COORDS.on()) y = line(g, mc, String.format("XYZ: %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
        if (Opt.FACING.on()) y = line(g, mc, "Facing: " + mc.player.getDirection().getName(), y);
        if (Opt.SPEED.on()) {
            double dx = mc.player.getX() - mc.player.xOld, dz = mc.player.getZ() - mc.player.zOld;
            y = line(g, mc, String.format("Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20), y);
        }
        if (Opt.PING.on() && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, mc, "Ping: " + info.getLatency() + " ms", y);
        }
        if (Opt.CPS.on()) y = line(g, mc, "CPS: " + cps, y);
        if (Opt.CLOCK.on()) y = line(g, mc, "Time: " + LocalTime.now().format(TIME), y);
        long secs = (System.currentTimeMillis() - START) / 1000;
        if (Opt.SESSION.on()) y = line(g, mc, "Session: " + secs / 60 + "m " + secs % 60 + "s", y);
        if (Opt.SPOTIFY.on() && !Extras.song.isEmpty()) y = line(g, mc, "Spotify: " + Extras.song, y, 0xFF1DB954);

        if (Opt.ARMOR.on()) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                ItemStack item = mc.player.getItemBySlot(slot);
                if (item.isEmpty() || !item.isDamageableItem()) continue;
                int left = item.getMaxDamage() - item.getDamageValue();
                y = line(g, mc, item.getHoverName().getString() + ": " + left, y);
            }
        }

        if (Opt.KEYS.on()) {
            y += 4;
            int x = Opt.SIDE.on() ? g.guiWidth() - 68 : 4;
            key(g, mc, mc.options.keyUp, "W", x + 22, y, 20);
            key(g, mc, mc.options.keyLeft, "A", x, y + 22, 20);
            key(g, mc, mc.options.keyDown, "S", x + 22, y + 22, 20);
            key(g, mc, mc.options.keyRight, "D", x + 44, y + 22, 20);
            key(g, mc, mc.options.keyAttack, "LMB", x, y + 44, 31);
            key(g, mc, mc.options.keyUse, "RMB", x + 33, y + 44, 31);
            key(g, mc, mc.options.keyJump, "SPACE", x, y + 66, 64);
        }
    }

    private static int line(GuiGraphicsExtractor g, Minecraft mc, String s, int y) {
        return line(g, mc, s, y, Opt.COLORS[TEXT[Opt.TEXT_COLOR.value]]);
    }

    private static int line(GuiGraphicsExtractor g, Minecraft mc, String s, int y, int color) {
        int x = Opt.SIDE.on() ? g.guiWidth() - mc.font.width(s) - 4 : 4;
        if (Opt.BACKGROUND.on()) g.fill(x - 2, y - 1, x + mc.font.width(s) + 2, y + 9, BG);
        g.text(mc.font, s, x, y, color, true);
        return y + 10;
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? ACCENT : BG);
        g.text(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, WHITE, true);
    }
}
