package dev.cosmic.module;

import dev.cosmic.util.ChunkScanner;
import net.minecraft.client.gui.DrawContext;

/** Chunk grid around you: gray = loaded, yellow = storage, magenta = sus, orange = base, white outline = you. */
public class ChunkRadar extends HudModule {
    private final Setting radius = num("Radius", 5, 2, 10, 1);
    private final Setting cell = num("Cell size", 6, 3, 12, 1);

    public ChunkRadar() { super("ChunkRadar", "HUD", "Chunk map of sus chunks, bases and storage", 4, 140); }

    @Override public void draw(DrawContext c, int x, int y) {
        int r = radius.i(), s = cell.i(), n = 2 * r + 1;
        size(c, x, y, n * s, n * s);
        if (mc.player == null) return;
        int pcx = mc.player.getChunkPos().x, pcz = mc.player.getChunkPos().z;
        var sus = ModuleManager.get(SusChunk.class);
        for (int dz = -r; dz <= r; dz++) for (int dx = -r; dx <= r; dx++) {
            int cx = pcx + dx, cz = pcz + dz, px = x + (dx + r) * s, py = y + (dz + r) * s;
            int col = 0xFF111118;
            if (mc.world.getChunkManager().isChunkLoaded(cx, cz)) col = 0xFF3A3A44;
            var i = ChunkScanner.get(cx, cz);
            if (i != null) {
                if (i.storage > 0) col = 0xFFE0C040;
                if (i.artificial >= sus.threshold.value) col = 0xFFD030D0;
                if (BaseFinder.score(i) >= ModuleManager.get(BaseFinder.class).threshold.value) col = 0xFFFF8A1F;
            }
            c.fill(px, py, px + s - 1, py + s - 1, col);
        }
        int px = x + r * s, py = y + r * s;
        c.fill(px, py, px + s - 1, py + 1, 0xFFFFFFFF); c.fill(px, py + s - 2, px + s - 1, py + s - 1, 0xFFFFFFFF);
        c.fill(px, py, px + 1, py + s - 1, 0xFFFFFFFF); c.fill(px + s - 2, py, px + s - 1, py + s - 1, 0xFFFFFFFF);
    }
}
