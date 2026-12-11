package dev.cosmic.gui;

import dev.cosmic.Config;
import dev.cosmic.module.HudModule;
import dev.cosmic.module.Module;
import dev.cosmic.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Click a HUD element to pick it up, move the mouse, click again to drop it. ESC to leave. */
public class HudEditor extends Screen {
    private HudModule sel;
    private int ox, oy;

    public HudEditor() { super(Text.literal("HUD Editor")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x44000000);
        c.drawTextWithShadow(textRenderer, "§dHUD Editor§f: click an element to pick it up, click again to drop. ESC to exit.", 8, height - 14, 0xFFFFFFFF);
        if (sel != null) { sel.hx = mx - ox; sel.hy = my - oy; }
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof HudModule h) || !h.enabled) continue;
            h.draw(c, h.hx, h.hy);
            int col = h == sel ? 0xFFFFD27A : 0xFF7A2CFF;
            c.fill(h.hx - 2, h.hy - 2, h.hx + h.w + 2, h.hy - 1, col);
            c.fill(h.hx - 2, h.hy + h.h + 1, h.hx + h.w + 2, h.hy + h.h + 2, col);
            c.fill(h.hx - 2, h.hy - 2, h.hx - 1, h.hy + h.h + 2, col);
            c.fill(h.hx + h.w + 1, h.hy - 2, h.hx + h.w + 2, h.hy + h.h + 2, col);
        }
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) click.x(), my = (int) click.y();
        if (sel != null) { sel = null; Config.save(); return true; }
        for (Module m : ModuleManager.all()) {
            if (m instanceof HudModule h && h.enabled && mx >= h.hx - 2 && mx <= h.hx + h.w + 2 && my >= h.hy - 2 && my <= h.hy + h.h + 2) {
                sel = h; ox = mx - h.hx; oy = my - h.hy; return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
