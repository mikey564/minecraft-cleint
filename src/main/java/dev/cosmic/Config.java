package dev.cosmic;

import com.google.gson.*;
import dev.cosmic.module.*;import dev.cosmic.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Saves/loads everything to .minecraft/config/cosmic/config.json */
public class Config {
    public static int menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;
    public static final List<Module> PENDING = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("cosmic/config.json"); }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("menuKey", menuKey);
            JsonObject mods = new JsonObject();
            for (Module m : ModuleManager.all()) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled); o.addProperty("key", m.key);
                JsonObject s = new JsonObject();
                for (Setting st : m.settings) s.addProperty(st.name, st.value);
                o.add("settings", s);
                if (m instanceof HudModule h) { o.addProperty("x", h.hx); o.addProperty("y", h.hy); }
                mods.add(m.name, o);
            }
            root.add("modules", mods);
            Files.createDirectories(path().getParent());
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        try {
            if (!Files.exists(path())) return;
            JsonObject root = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
            if (root.has("menuKey")) menuKey = root.get("menuKey").getAsInt();
            JsonObject mods = root.getAsJsonObject("modules");
            if (mods == null) return;
            for (Module m : ModuleManager.all()) {
                if (!mods.has(m.name)) continue;
                JsonObject o = mods.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("enabled") && o.get("enabled").getAsBoolean() && m.persist) PENDING.add(m);
                if (o.has("settings")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("settings").entrySet())
                    for (Setting st : m.settings) if (st.name.equals(e.getKey())) st.value = e.getValue().getAsDouble();
                if (m instanceof HudModule h) {
                    if (o.has("x")) h.hx = o.get("x").getAsInt();
                    if (o.has("y")) h.hy = o.get("y").getAsInt();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Enabling needs a loaded world (Xray reloads chunks etc.), so it is deferred until we're in one. */
    public static void applyPending() {
        for (Module m : PENDING) m.setEnabled(true);
        PENDING.clear();
    }
}
