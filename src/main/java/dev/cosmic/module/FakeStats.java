package dev.cosmic.module;

import net.minecraft.client.gui.DrawContext;

/** Cosmetic panel with numbers you set yourself. Nothing is sent anywhere. */
public class FakeStats extends HudModule {
    private final Setting kills = num("Kills", 1337, 0, 99999, 10);
    private final Setting deaths = num("Deaths", 42, 0, 99999, 1);
    private final Setting wins = num("Wins", 250, 0, 99999, 5);
    private final Setting streak = num("Streak", 17, 0, 999, 1);
    private final Setting hours = num("Hours", 420, 0, 99999, 10);

    public FakeStats() { super("FakeStats", "HUD", "Cosmetic stats panel with custom numbers", 4, 50); }

    @Override public void draw(DrawContext c, int x, int y) {
        double kdr = deaths.value == 0 ? kills.value : kills.value / deaths.value;
        String[] l = {"§dStats", "Kills: " + kills.i(), "Deaths: " + deaths.i(), String.format("KDR: %.2f", kdr),
                "Wins: " + wins.i(), "Streak: " + streak.i(), "Playtime: " + hours.i() + "h"};
        size(c, x, y, 95, l.length * 11);
        for (int i = 0; i < l.length; i++) c.drawTextWithShadow(mc.textRenderer, l[i], x, y + i * 11, 0xFFFFFFFF);
    }
}
