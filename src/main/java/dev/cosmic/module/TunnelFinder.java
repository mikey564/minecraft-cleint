package dev.cosmic.module;

import dev.cosmic.util.Esp2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

/** Finds straight 1x2 corridors enclosed by solid blocks (mineshaft-style tunnels, player-dug tunnels). */
public class TunnelFinder extends Module {
    private final Setting radius = num("Radius", 14, 4, 24, 2);
    private final Setting minLen = num("Min length", 6, 3, 16, 1);
    private final List<BlockPos> found = new ArrayList<>();
    private final BlockPos.Mutable mp = new BlockPos.Mutable();
    private int timer;

    public TunnelFinder() { super("TunnelFinder", "World", "Highlights enclosed straight tunnels"); }

    private boolean solid(int x, int y, int z) { mp.set(x, y, z); return mc.world.getBlockState(mp).isSolidBlock(mc.world, mp); }
    private boolean air(int x, int y, int z) { mp.set(x, y, z); return mc.world.getBlockState(mp).isAir(); }

    private boolean cell(int x, int y, int z, int px, int pz) {
        return air(x, y, z) && air(x, y + 1, z) && solid(x, y - 1, z) && solid(x, y + 2, z)
                && solid(x + px, y, z + pz) && solid(x - px, y, z - pz)
                && solid(x + px, y + 1, z + pz) && solid(x - px, y + 1, z - pz);
    }

    private boolean tunnel(int x, int y, int z, int ax, int az) {
        int px = az, pz = ax, n = 1;
        for (int k = 1; k <= 8 && cell(x + ax * k, y, z + az * k, px, pz); k++) n++;
        for (int k = 1; k <= 8 && cell(x - ax * k, y, z - az * k, px, pz); k++) n++;
        return n >= minLen.i();
    }

    @Override public void onTick() {
        if (timer-- > 0) return;
        timer = 20;
        found.clear();
        BlockPos c = mc.player.getBlockPos();
        int r = radius.i();
        for (int x = c.getX() - r; x <= c.getX() + r; x++)
            for (int y = Math.max(mc.world.getBottomY() + 1, c.getY() - r); y <= c.getY() + r; y++)
                for (int z = c.getZ() - r; z <= c.getZ() + r; z++) {
                    if (!air(x, y, z) || !air(x, y + 1, z) || !solid(x, y - 1, z) || !solid(x, y + 2, z)) continue;
                    if (tunnel(x, y, z, 1, 0) || tunnel(x, y, z, 0, 1)) { found.add(new BlockPos(x, y, z)); if (found.size() >= 500) return; }
                }
    }

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || !Esp2D.begin(c)) return;
        for (BlockPos p : found) Esp2D.box(c, new Box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 2, p.getZ() + 1), 0x33FF99);
    }
}
