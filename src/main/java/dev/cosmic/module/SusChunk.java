package dev.cosmic.module;

import dev.cosmic.util.ChunkScanner;
import dev.cosmic.util.Esp2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

public class SusChunk extends Module {
    public final Setting threshold = num("Threshold", 12, 3, 300, 1);
    private final Setting announce = bool("Chat alert", true);
    private final Set<Long> alerted = new HashSet<>();

    public SusChunk() { super("SusChunk", "World", "Flags chunks with player-made blocks"); }
    @Override protected void onEnable() { alerted.clear(); }

    @Override public void onTick() {
        if (!announce.on()) return;
        for (var e : ChunkScanner.all().entrySet()) {
            if (e.getValue().artificial < threshold.value || !alerted.add(e.getKey())) continue;
            int cx = (int) (e.getKey() >> 32), cz = (int) (long) e.getKey();
            mc.player.sendMessage(Text.literal("§d[Cosmic] §fSus chunk at " + cx * 16 + ", " + cz * 16
                    + " (score " + e.getValue().artificial + ")"), false);
        }
    }

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || !Esp2D.begin(c)) return;
        for (var e : ChunkScanner.all().entrySet()) {
            var i = e.getValue();
            if (i.artificial < threshold.value) continue;
            int cx = (int) (e.getKey() >> 32), cz = (int) (long) e.getKey();
            Vec3d p = new Vec3d(cx * 16 + 8, i.avgY, cz * 16 + 8);
            Esp2D.label(c, p, "SUS " + i.artificial + " | " + (int) Esp2D.distance(p) + "m", 0xFF3DFF);
        }
    }
}
