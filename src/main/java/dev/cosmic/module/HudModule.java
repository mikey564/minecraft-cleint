package dev.cosmic.module;

import dev.cosmic.gui.HudEditor;
import net.minecraft.client.gui.DrawContext;

/** A module that draws a movable HUD element (positions are edited in the HUD Editor). */
public abstract class HudModule extends Module {
    public int hx, hy, w = 80, h = 20;

    protected HudModule(String name, String category, String desc, int x, int y) { super(name, category, desc); hx = x; hy = y; }

    /** Draw at (x,y) and call size(...) so the editor knows the bounds. */
    public abstract void draw(DrawContext c, int x, int y);

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || mc.currentScreen instanceof HudEditor) return;
        draw(c, hx, hy);
    }

    protected void size(DrawContext c, int x, int y, int w, int h) {
        this.w = w; this.h = h;
        c.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0x90000000);
    }
}
