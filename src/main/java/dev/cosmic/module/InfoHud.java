package dev.cosmic.module;

import net.minecraft.client.gui.DrawContext;

public class InfoHud extends HudModule {
    public InfoHud() { super("Info", "HUD", "Watermark and coordinates", 4, 4); }
    @Override public void draw(DrawContext c, int x, int y) {
        String[] l = {"§dCosmic §fClient", mc.player == null ? "XYZ: -" :
                String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())};
        size(c, x, y, 110, l.length * 11);
        for (int i = 0; i < l.length; i++) c.drawTextWithShadow(mc.textRenderer, l[i], x, y + i * 11, 0xFFFFFFFF);
    }
}
