package dev.nova;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

final class NovaMenu extends Screen {
    private static final int PINK = 0xFFFF4FA3, BLACK = 0xF20B0A0D, CARD = 0xFF17141B,
            HOVER = 0xFF2A1D29, WHITE = 0xFFFFFFFF, GREY = 0xFF8C8592, W = 320, H = 224;

    private static final Style CLEAN = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("nova", "clean")));

    private static Boolean hasFont; // checked once, not every frame

    private static Component clean(String s) {
        if (hasFont == null) {
            var files = Minecraft.getInstance().getResourceManager();
            hasFont = files.getResource(Identifier.fromNamespaceAndPath("nova", "font/clean.json")).isPresent()
                    && files.getResource(Identifier.fromNamespaceAndPath("nova", "font/quicksand.ttf")).isPresent();
        }
        return hasFont ? Component.literal(s).withStyle(CLEAN) : Component.literal(s);
    }

    // Buttons handle the clicks; this screen does the drawing.
    private record Tile(Button button, Supplier<String> label, Opt opt, int tabIndex) {}

    private final List<Tile> tiles = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    private int tab = 0;

    NovaMenu() {
        super(Component.literal("Nova Client"));
    }

    @Override
    protected void init() {
        tiles.clear();
        int left = (width - W) / 2, top = (height - H) / 2;
        for (int i = 0; i < Opt.TABS.length; i++) {
            int t = i;
            String name = Opt.TABS[i];
            add(left + 10 + i * 102, top + 30, 96, 18, () -> name, null, i, () -> {
                tab = t;
                rebuildWidgets();
            });
        }
        int n = 0;
        for (Opt o : Opt.values()) {
            if (o.tab != tab) continue;
            add(left + 10 + (n % 2) * 153, top + 56 + (n / 2) * 23, 147, 20, () -> o.label, o, -1, () -> {
                o.next();
                Opt.save();
            });
            n++;
        }
        add(width / 2 - 45, top + H - 24, 90, 18, () -> "Done", null, -1, this::onClose);
    }

    private void add(int x, int y, int w, int h, Supplier<String> label, Opt opt, int tabIndex, Runnable action) {
        Button b = Button.builder(Component.literal(label.get()), button -> action.run())
                .bounds(x, y, w, h).build();
        addWidget(b); // clickable, but not drawn in the vanilla style
        tiles.add(new Tile(b, label, opt, tabIndex));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        int slide = Math.round((1 - ease) * 30);
        int left = (width - W) / 2, top = (height - H) / 2 + slide;

        g.fill(0, 0, width, height, fade(0x80000000, ease));
        Scenery.draw(g, width, height, ease);
        box(g, left - 1, top - 1, W + 2, H + 2, fade(PINK, ease));
        box(g, left, top, W, H, fade(BLACK, ease));
        Scenery.logo(g, left + 19, top + 13, ease);
        g.text(font, clean("NOVA"), left + 31, top + 11, fade(PINK, ease), false);
        g.text(font, clean("CLIENT"), left + 35 + font.width(clean("NOVA")), top + 11, fade(WHITE, ease), false);
        g.fill(left + 10, top + 24, left + W - 10, top + 25, fade(PINK, ease));

        for (Tile tile : tiles) {
            Button b = tile.button();
            int x = b.getX(), y = b.getY() + slide, w = b.getWidth(), h = b.getHeight();
            boolean hover = b.isMouseOver(mouseX, mouseY);
            boolean selected = tile.tabIndex() == tab;
            box(g, x, y, w, h, fade(selected ? PINK : hover ? HOVER : CARD, ease));
            if (hover && !selected) g.fill(x, y + 3, x + 2, y + h - 3, fade(PINK, ease));

            String s = tile.label().get();
            Opt o = tile.opt();
            int textY = y + (h - 8) / 2;
            if (o == null) {
                g.text(font, clean(s), x + (w - font.width(clean(s))) / 2, textY,
                        fade(selected ? BLACK : WHITE, ease), false);
                continue;
            }
            g.text(font, clean(s), x + 7, textY, fade(o.on() ? WHITE : GREY, ease), false);
            if (o.states.length == 2 && o.states[0].equals("OFF")) {
                box(g, x + w - 26, y + 5, 20, 10, fade(o.on() ? PINK : 0xFF3A3540, ease));
                int knob = o.on() ? x + w - 15 : x + w - 25;
                box(g, knob, y + 6, 8, 8, fade(WHITE, ease));
            } else {
                String v = o.states[o.value];
                g.text(font, clean(v), x + w - 7 - font.width(clean(v)), textY, fade(PINK, ease), false);
            }
        }
    }

    // A rectangle with softened corners.
    private static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    // Scales the transparency for the fade-in (kept above zero so text stays valid).
    private static int fade(int color, float amount) {
        int alpha = Math.max(8, Math.round((color >>> 24) * amount));
        return (alpha << 24) | (color & 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
