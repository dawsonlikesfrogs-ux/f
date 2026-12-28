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

    static boolean hud = true;
    static boolean autoSprint = false;
    private Integer savedFov;

    @Override
    public void onInitializeClient() {
        KeyMapping hudKey = key("hud", InputConstants.KEY_H);
        KeyMapping sprintKey = key("sprint", InputConstants.KEY_G);
        KeyMapping zoomKey = key("zoom", InputConstants.KEY_C);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nova", "hud"), g -> NovaHud.render(g, null));
        Extras.init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (hudKey.consumeClick()) hud = !hud;
            while (sprintKey.consumeClick()) {
                autoSprint = !autoSprint;
                if (!autoSprint) client.options.keySprint.setDown(false);
            }
            if (autoSprint && client.player != null) client.options.keySprint.setDown(true);
            zoom(client, zoomKey.isDown());
        });
    }

    // Uses the vanilla FOV setting (minimum 30), then restores your value.
    private void zoom(Minecraft client, boolean held) {
        if (held && savedFov == null) {
            savedFov = client.options.fov().get();
            client.options.fov().set(30);
        } else if (!held && savedFov != null) {
            client.options.fov().set(savedFov);
            savedFov = null;
        }
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.nova." + name, code, CATEGORY));
    }
}
