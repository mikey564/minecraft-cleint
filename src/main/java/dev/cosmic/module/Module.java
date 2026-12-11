package dev.cosmic.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    public final String name, category, desc;
    public boolean enabled;
    public boolean persist = true;   // remember on/off between launches
    public int key = -1;             // -1 = unbound
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String category, String desc) { this.name = name; this.category = category; this.desc = desc; }

    protected Setting bool(String n, boolean v) { Setting s = new Setting(n, v); settings.add(s); return s; }
    protected Setting num(String n, double v, double min, double max, double step) {
        Setting s = new Setting(n, v, min, max, step); settings.add(s); return s;
    }

    public void toggle() { setEnabled(!enabled); }
    public void setEnabled(boolean e) {
        if (e == enabled) return;
        enabled = e;
        if (e) onEnable(); else onDisable();
    }
    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onHud(DrawContext ctx) {}
}
