package dev.cosmic.module;

import net.minecraft.client.gui.DrawContext;
import java.util.List;

public class ModuleList extends HudModule {
    public ModuleList() { super("ModuleList", "HUD", "Active modules", 300, 4); }
    @Override public void draw(DrawContext c, int x, int y) {
        List<Module> on = ModuleManager.all().stream().filter(m -> m.enabled && !(m instanceof HudModule)).toList();
        int w = 70;
        for (Module m : on) w = Math.max(w, mc.textRenderer.getWidth(m.name));
        size(c, x, y, w, Math.max(11, on.size() * 10));
        if (on.isEmpty()) c.drawTextWithShadow(mc.textRenderer, "(none)", x, y, 0xFF888888);
        int i = 0;
        for (Module m : on) c.drawTextWithShadow(mc.textRenderer, m.name, x, y + 10 * i++, 0xFFB46CFF);
    }
}
