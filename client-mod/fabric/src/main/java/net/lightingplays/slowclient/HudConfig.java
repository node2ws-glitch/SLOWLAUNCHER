package net.lightingplays.slowclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("slowclient-hud.json");

    final int x;
    final int y;
    final boolean showFps;
    final boolean showCoordinates;
    final boolean showPing;
    final boolean showDimension;

    private HudConfig(int x, int y, boolean showFps, boolean showCoordinates,
                      boolean showPing, boolean showDimension) {
        this.x = Math.max(0, x);
        this.y = Math.max(0, y);
        this.showFps = showFps;
        this.showCoordinates = showCoordinates;
        this.showPing = showPing;
        this.showDimension = showDimension;
    }

    static HudConfig load() {
        try {
            if (!Files.exists(FILE)) {
                HudConfig defaults = new HudConfig(8, 8, true, true, true, false);
                defaults.save();
                return defaults;
            }
            JsonObject json = GSON.fromJson(Files.readString(FILE), JsonObject.class);
            if (json == null) json = new JsonObject();
            return new HudConfig(
                integer(json, "x", 8),
                integer(json, "y", 8),
                bool(json, "showFps", true),
                bool(json, "showCoordinates", true),
                bool(json, "showPing", true),
                bool(json, "showDimension", false)
            );
        } catch (Exception ignored) {
            return new HudConfig(8, 8, true, true, true, false);
        }
    }

    private void save() throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("x", x);
        json.addProperty("y", y);
        json.addProperty("showFps", showFps);
        json.addProperty("showCoordinates", showCoordinates);
        json.addProperty("showPing", showPing);
        json.addProperty("showDimension", showDimension);
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(json));
    }

    private static int integer(JsonObject json, String key, int fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive()
            ? json.get(key).getAsInt() : fallback;
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive()
            ? json.get(key).getAsBoolean() : fallback;
    }
}
