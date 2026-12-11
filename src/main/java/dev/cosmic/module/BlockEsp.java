package dev.cosmic.module;

import dev.cosmic.util.BlockGroup;
import dev.cosmic.util.Esp2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Highlights chosen ore/block types through walls. */
public class BlockEsp extends Module {
    private final Setting radius = num("Radius", 20, 4, 40, 2);
    private final Map<BlockGroup, Setting> groups = new EnumMap<>(BlockGroup.class);
    private final List<BlockPos> found = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private int timer;

    public BlockEsp() {
        super("BlockEsp", "Visual", "Ore ESP through walls");
        for (BlockGroup g : BlockGroup.values()) groups.put(g, bool(g.label, g.defaultOn));
    }

    @Override public void onTick() {
        if (timer-- > 0) return;
        timer = 10;
        found.clear(); colors.clear();
        BlockPos c = mc.player.getBlockPos();
        int r = radius.i();
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            m.set(c.getX() + x, c.getY() + y, c.getZ() + z);
            if (m.getY() < mc.world.getBottomY() || m.getY() >= (mc.world.getBottomY() + mc.world.getHeight())) continue;
            BlockGroup g = BlockGroup.of(mc.world.getBlockState(m).getBlock());
            if (g != null && groups.get(g).on()) { found.add(m.toImmutable()); colors.add(g.color); if (found.size() >= 800) return; }
        }
    }

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || !Esp2D.begin(c)) return;
        for (int i = 0; i < found.size(); i++) Esp2D.box(c, new Box(found.get(i)), colors.get(i));
    }
}
