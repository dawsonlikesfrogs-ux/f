package dev.nova;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Every menu setting. Index 0 of a toggle is OFF. */
enum Opt {
    HUD(0, "Show HUD", 1), FPS(0, "FPS", 1), COORDS(0, "Coordinates", 1), FACING(0, "Facing", 1),
    ARMOR(0, "Durability", 1), KEYS(0, "Keystrokes", 1), CPS(0, "CPS", 1), SESSION(0, "Session timer", 1),
    CLOCK(0, "Real clock", 0), PING(0, "Ping", 0), SPEED(0, "Speed", 0), SPOTIFY(0, "Spotify song", 1),
    CROSSHAIR(1, "Crosshair", 0, "Normal", "Cross", "Dot", "Gap"),
    CROSS_COLOR(1, "Crosshair color", 0, "Green", "White", "Red", "Cyan", "Pink"),
    TEXT_COLOR(1, "Text color", 0, "White", "Green", "Red", "Cyan", "Pink"),
    SIDE(1, "HUD side", 0, "Left", "Right"),
    BACKGROUND(1, "Text background", 0),
    SPRINT(2, "Auto sprint", 0), BOOST(2, "FPS boost", 0),
    ZOOM(2, "Zoom FOV", 0, "30", "40", "50");

    static final int[] COLORS = {0xFF00FF66, 0xFFFFFFFF, 0xFFFF5555, 0xFF55FFFF, 0xFFFF77CC};
    static final String[] TABS = {"HUD", "Looks", "Game"};

    final int tab;
    final String label;
    final String[] states;
    int value;

    Opt(int tab, String label, int value, String... states) {
        this.tab = tab;
        this.label = label;
        this.value = value;
        this.states = states.length == 0 ? new String[]{"OFF", "ON"} : states;
    }

    boolean on() { return value != 0; }
    String text() { return label + ": " + states[value]; }
    void next() { value = (value + 1) % states.length; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("nova.properties"); }

    static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            for (Opt o : values()) {
                if (o == BOOST) continue;
                int v = Integer.parseInt(p.getProperty(o.name(), "" + o.value));
                if (v >= 0 && v < o.states.length) o.value = v;
            }
        } catch (Exception ignored) {
            // No saved settings yet: keep the defaults.
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Opt o : values()) p.setProperty(o.name(), "" + o.value);
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Nova Client");
        } catch (Exception e) {
            System.err.println("Nova: could not save settings: " + e);
        }
    }
}
