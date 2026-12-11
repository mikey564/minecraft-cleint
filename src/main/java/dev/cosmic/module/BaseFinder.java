package dev.cosmic.module;

import dev.cosmic.util.ChunkScanner;
import dev.cosmic.util.Esp2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

/** Like SusChunk but weights storage heavily, so it surfaces actual bases (chests + building blocks). */
public class BaseFinder extends Module {
    public final Setting threshold = num("Score", 30, 5, 500, 5);
    public final Setting maxLabels = num("Labels", 8, 1, 30, 1);

    public BaseFinder() { super("BaseFinder", "World", "Finds likely bases (storage + builds)"); }

    public static int score(ChunkScanner.Info i) { return i.artificial + i.storage * 8; }

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || !Esp2D.begin(c)) return;
        int shown = 0;
        for (var e : ChunkScanner.all().entrySet()) {
            var i = e.getValue();
            if (score(i) < threshold.value) continue;
            int cx = (int) (e.getKey() >> 32), cz = (int) (long) e.getKey();
            Vec3d p = new Vec3d(cx * 16 + 8, i.avgY + 2, cz * 16 + 8);
            Esp2D.label(c, p, "BASE " + score(i) + " | " + (int) Esp2D.distance(p) + "m", 0xFF9A1F);
            if (++shown >= maxLabels.i()) break;
        }
    }
}
