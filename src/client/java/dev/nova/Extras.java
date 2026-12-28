package dev.nova;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayDeque;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

final class Extras {
    static volatile String song = "";
    private static int oldDistance;
    private static boolean boosted;
    private static boolean oldShadows, wasDown;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();

    static void init() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nova", "extras"));
        KeyMapping crosshair = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.nova.crosshair", InputConstants.KEY_K, cat));
        KeyMapping fps = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.nova.boost", InputConstants.KEY_B, cat));

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR,
                vanilla -> g -> {
                    if (!Opt.CROSSHAIR.on()) vanilla.extractRenderState(g);
                    else draw(g);
                });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (crosshair.consumeClick()) { Opt.CROSSHAIR.next(); Opt.save(); }
            while (fps.consumeClick()) Opt.BOOST.next();
            if (Opt.BOOST.on() != boosted) toggleBoost(mc);
        });

        Thread t = new Thread(Extras::watchSpotify, "nova-spotify");
        t.setDaemon(true);
        t.start();
    }

    // 0 = normal, 1 = green cross, 2 = dot, 3 = gap cross
    private static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden()) return;
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, c = Opt.COLORS[Opt.CROSS_COLOR.value];
        if (Opt.CROSSHAIR.value == 2) {
            g.fill(x - 1, y - 1, x + 1, y + 1, c);
            return;
        }
        int gap = Opt.CROSSHAIR.value == 3 ? 3 : 0;
        g.fill(x - 5, y, x - gap, y + 1, c);
        g.fill(x + 1 + gap, y, x + 6, y + 1, c);
        g.fill(x, y - 5, x + 1, y - gap, c);
        g.fill(x, y + 1 + gap, x + 1, y + 6, c);
        if (gap == 0) g.fill(x, y, x + 1, y + 1, c);
    }

    static int cps(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean down = mc.options.keyAttack.isDown();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.remove();
        return clicks.size();
    }

    private static void toggleBoost(Minecraft mc) {
        boosted = !boosted;
        if (boosted) {
            oldDistance = mc.options.renderDistance().get();
            oldShadows = mc.options.entityShadows().get();
            mc.options.renderDistance().set(Math.min(oldDistance, 8));
            mc.options.entityShadows().set(false);
        } else {
            mc.options.renderDistance().set(oldDistance);
            mc.options.entityShadows().set(oldShadows);
        }
    }

    // Windows only: the Spotify window title is "Artist - Song" while playing.
    private static void watchSpotify() {
        if (!System.getProperty("os.name").startsWith("Windows")) return;
        while (true) {
            try {
                Process p = new ProcessBuilder("tasklist", "/v", "/fo", "csv", "/nh",
                        "/fi", "imagename eq Spotify.exe").start();
                String found = "";
                Charset cs = Charset.forName(System.getProperty("native.encoding", "UTF-8"));
                try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), cs))) {
                    String row;
                    while ((row = r.readLine()) != null) {
                        String[] cols = row.split("\",\"");
                        String title = cols[cols.length - 1].replace("\"", "");
                        if (title.contains(" - ")) found = title;
                    }
                }
                song = found;
                Thread.sleep(5000);
            } catch (Exception e) {
                song = "";
                return;
            }
        }
    }
}
