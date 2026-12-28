package dev.nova;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class NovaMenu extends Screen {
    private int tab = 0;

    NovaMenu() {
        super(Component.literal("Nova Client"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 154, top = Math.max(10, height / 2 - 100);
        for (int i = 0; i < Opt.TABS.length; i++) {
            int t = i;
            String name = i == tab ? "[ " + Opt.TABS[i] + " ]" : Opt.TABS[i];
            addRenderableWidget(Button.builder(Component.literal(name), b -> {
                tab = t;
                rebuildWidgets();
            }).bounds(left + i * 104, top, 100, 20).build());
        }
        int n = 0;
        for (Opt o : Opt.values()) {
            if (o.tab != tab) continue;
            addRenderableWidget(Button.builder(Component.literal(o.text()), b -> {
                o.next();
                b.setMessage(Component.literal(o.text()));
                Opt.save();
            }).bounds(left + (n % 2) * 156, top + 28 + (n / 2) * 24, 152, 20).build());
            n++;
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, top + 178, 100, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
