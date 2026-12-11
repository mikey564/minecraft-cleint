package dev.cosmic.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

/** Totem counter, pop counter, pop chat alerts, and option to hide the vanilla totem animation. */
public class TotemTweaks extends HudModule {
    public static TotemTweaks I;
    private static final Map<Integer, Integer> POPS = new HashMap<>();
    private final Setting counter = bool("Show counter", true);
    private final Setting alert = bool("Chat alert", true);
    public final Setting hideAnim = bool("Hide animation", false);

    public TotemTweaks() { super("Totems", "HUD", "Totem count, pop counter, pop alerts", 4, 330); I = this; }
    public static boolean hideAnimation() { return I != null && I.enabled && I.hideAnim.on(); }

    public static void onPop(Entity e) {
        if (I == null || !I.enabled || e == null) return;
        int n = POPS.merge(e.getId(), 1, Integer::sum);
        if (I.alert.on() && mc.player != null)
            mc.player.sendMessage(Text.literal("§d[Cosmic] §f" + e.getName().getString() + " popped a totem (" + n + ")"), false);
    }

    @Override public void draw(DrawContext c, int x, int y) {
        int have = 0;
        if (mc.player != null) {
            var inv = mc.player.getInventory();
            for (int i = 0; i < inv.size(); i++) if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) have += inv.getStack(i).getCount();
        }
        int mine = mc.player == null ? 0 : POPS.getOrDefault(mc.player.getId(), 0);
        String[] l = counter.on() ? new String[]{"§dTotems: §f" + have, "Your pops: " + mine} : new String[]{"Your pops: " + mine};
        size(c, x, y, 90, l.length * 11);
        for (int i = 0; i < l.length; i++) c.drawTextWithShadow(mc.textRenderer, l[i], x, y + i * 11, 0xFFFFFFFF);
    }
}
