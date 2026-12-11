package dev.cosmic.gui;

import dev.cosmic.Config;
import dev.cosmic.module.*;import dev.cosmic.module.Module;
import dev.cosmic.util.KeyUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;

/**
 * Left-click module = toggle, right-click = expand.
 * In an expanded module: "Bind" row (click, then press a key; ESC clears) and its settings (left = up/toggle, right = down).
 */
public class ClickGui extends Screen {
    private static final int W = 112, H = 13, TOP = 24;
    private final Set<Module> open = new HashSet<>();
    private Module listening;
    private boolean listenMenu, armed;

    public ClickGui() { super(Text.literal("Cosmic")); }

    public boolean isListening() { return listening != null || listenMenu; }
    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return !isListening(); }
    @Override public void removed() { Config.save(); }

    @Override
    public void tick() {
        super.tick();
        if (!isListening()) return;
        boolean any = false;
        for (int k = 32; k <= 348; k++) if (KeyUtil.down(k)) { any = true; break; }
        if (!armed) { if (!any) armed = true; return; }   // wait until the click that started listening is over
        for (int k = 32; k <= 348; k++) {
            if (!KeyUtil.down(k)) continue;
            if (listenMenu) { if (k != 256) Config.menuKey = k; }
            else listening.key = (k == 256) ? -1 : k;
            listening = null; listenMenu = false; armed = false;
            Config.save();
            return;
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x66000000);
        layout(c, mx, my, -1);
        c.drawTextWithShadow(textRenderer, isListening() ? "§ePress a key... (ESC = clear)" : "§7Left-click toggle | Right-click expand", 12, height - 36, 0xFFFFFFFF);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (isListening()) return true;
        if (layout(null, (int) click.x(), (int) click.y(), click.button())) return true;
        return super.mouseClicked(click, doubled);
    }

    private boolean layout(DrawContext c, int mx, int my, int button) {
        int x = 12;
        for (String cat : ModuleManager.CATEGORIES) {
            if (c != null) {
                c.fill(x, TOP - 14, x + W, TOP, 0xFF7A2CFF);
                c.drawTextWithShadow(textRenderer, cat, x + 4, TOP - 11, 0xFFFFFFFF);
            }
            int y = TOP;
            for (Module m : ModuleManager.all()) {
                if (!m.category.equals(cat)) continue;
                boolean hover = in(mx, my, x, y);
                if (c != null) {
                    c.fill(x, y, x + W, y + H, m.enabled ? 0xFF4B1FA8 : (hover ? 0xFF2A2A3A : 0xFF16161F));
                    c.drawTextWithShadow(textRenderer, m.name, x + 4, y + 3, m.enabled ? 0xFFFFFFFF : 0xFFAAAAAA);
                    if (hover) c.drawTooltip(textRenderer, Text.literal(m.desc), mx, my);
                } else if (hover) {
                    if (button == 0) { m.toggle(); Config.save(); }
                    else if (button == 1) { if (!open.remove(m)) open.add(m); }
                    return true;
                }
                y += H;
                if (!open.contains(m)) continue;

                boolean bh = in(mx, my, x, y);
                if (c != null) {
                    c.fill(x, y, x + W, y + H, bh ? 0xFF24243A : 0xFF101018);
                    String t = (listening == m) ? "Bind: ..." : "Bind: " + KeyUtil.name(m.key);
                    c.drawTextWithShadow(textRenderer, t, x + 8, y + 3, 0xFFFFD27A);
                } else if (bh) { listening = m; listenMenu = false; armed = false; return true; }
                y += H;

                for (Setting s : m.settings) {
                    boolean sh = in(mx, my, x, y);
                    if (c != null) {
                        c.fill(x, y, x + W, y + H, sh ? 0xFF24243A : 0xFF101018);
                        c.drawTextWithShadow(textRenderer, s.name + ": " + s.display(), x + 8, y + 3, 0xFFCFA8FF);
                    } else if (sh) { s.adjust(button == 1 ? -1 : 1); Config.save(); return true; }
                    y += H;
                }
            }
            x += W + 6;
        }
        // bottom buttons
        int by = height - 22;
        boolean h1 = mx >= 12 && mx < 112 && my >= by && my < by + 16;
        boolean h2 = mx >= 118 && mx < 258 && my >= by && my < by + 16;
        if (c != null) {
            c.fill(12, by, 112, by + 16, h1 ? 0xFF4B1FA8 : 0xFF2A1A60);
            c.drawTextWithShadow(textRenderer, "HUD Editor", 22, by + 4, 0xFFFFFFFF);
            c.fill(118, by, 258, by + 16, h2 ? 0xFF4B1FA8 : 0xFF2A1A60);
            c.drawTextWithShadow(textRenderer, listenMenu ? "Menu key: ..." : "Menu key: " + KeyUtil.name(Config.menuKey), 126, by + 4, 0xFFFFFFFF);
        } else {
            if (h1) { client.setScreen(new HudEditor()); return true; }
            if (h2) { listenMenu = true; listening = null; armed = false; return true; }
        }
        return false;
    }

    private static boolean in(int mx, int my, int x, int y) { return mx >= x && mx < x + W && my >= y && my < y + H; }
}
