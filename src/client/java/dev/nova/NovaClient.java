package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class NovaClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nova", "main"));

    private Integer savedFov;
    private boolean sprinting;

    @Override
    public void onInitializeClient() {
        Opt.load();
        KeyMapping menuKey = key("menu", InputConstants.KEY_RSHIFT);
        KeyMapping hudKey = key("hud", InputConstants.KEY_H);
        KeyMapping sprintKey = key("sprint", InputConstants.KEY_G);
        KeyMapping zoomKey = key("zoom", InputConstants.KEY_C);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nova", "hud"), g -> NovaHud.render(g, null));
        Extras.init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) client.gui.setScreen(new NovaMenu());
            while (hudKey.consumeClick()) { Opt.HUD.next(); Opt.save(); }
            while (sprintKey.consumeClick()) { Opt.SPRINT.next(); Opt.save(); }
            if (client.player != null) {
                if (Opt.SPRINT.on()) client.options.keySprint.setDown(true);
                else if (sprinting) client.options.keySprint.setDown(false);
                sprinting = Opt.SPRINT.on();
            }
            zoom(client, zoomKey.isDown());
        });
    }

    // Uses the vanilla FOV setting (minimum 30), then restores your value.
    private void zoom(Minecraft client, boolean held) {
        if (held && savedFov == null) {
            savedFov = client.options.fov().get();
            client.options.fov().set(30 + Opt.ZOOM.value * 10);
        } else if (!held && savedFov != null) {
            client.options.fov().set(savedFov);
            savedFov = null;
        }
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.nova." + name, code, CATEGORY));
    }
}
