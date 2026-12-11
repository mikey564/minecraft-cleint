package dev.cosmic.module;

import dev.cosmic.util.BlockGroup;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;

/** Samples the area around you and reports cave volume, lava, water, ores and dark spawn spots. */
public class CaveAnalyzer extends HudModule {
    private final Setting radius = num("Radius", 12, 4, 20, 2);
    private int caveAir, total, lava, water, ores, dark;
    private int timer;

    public CaveAnalyzer() { super("CaveAnalyzer", "HUD", "Cave volume, lava, ores and dark spots nearby", 4, 230); }

    @Override public void onTick() {
        if (timer-- > 0) return;
        timer = 20;
        caveAir = total = lava = water = ores = dark = 0;
        BlockPos c = mc.player.getBlockPos();
        int r = radius.i();
        BlockPos.Mutable m = new BlockPos.Mutable(), below = new BlockPos.Mutable();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            int wx = c.getX() + x, wz = c.getZ() + z;
            int surface = mc.world.getTopY(Heightmap.Type.WORLD_SURFACE, wx, wz);
            for (int y = -r; y <= r; y++) {
                int wy = c.getY() + y;
                if (wy < mc.world.getBottomY() || wy >= (mc.world.getBottomY() + mc.world.getHeight())) continue;
                m.set(wx, wy, wz);
                BlockState s = mc.world.getBlockState(m);
                total++;
                if (s.isOf(Blocks.LAVA)) lava++;
                else if (s.isOf(Blocks.WATER)) water++;
                else if (BlockGroup.of(s.getBlock()) != null) ores++;
                else if (s.isAir() && wy < surface - 3) {
                    caveAir++;
                    below.set(wx, wy - 1, wz);
                    if (mc.world.getBlockState(below).isSolidBlock(mc.world, below)
                            && mc.world.getLightLevel(LightType.BLOCK, m) == 0 && mc.world.getLightLevel(LightType.SKY, m) == 0) dark++;
                }
            }
        }
    }

    @Override public void draw(DrawContext c, int x, int y) {
        String[] l = {"§dCave Analyzer", String.format("Cave air: %d (%.0f%%)", caveAir, total == 0 ? 0 : 100.0 * caveAir / total),
                (lava > 0 ? "§c" : "§f") + "Lava: " + lava, "Water: " + water, "Ores: " + ores, "Dark spawn spots: " + dark};
        size(c, x, y, 130, l.length * 11);
        for (int i = 0; i < l.length; i++) c.drawTextWithShadow(mc.textRenderer, l[i], x, y + i * 11, 0xFFFFFFFF);
    }
}
