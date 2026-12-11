package dev.cosmic.module;

import dev.cosmic.util.BlockGroup;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import java.util.EnumMap;
import java.util.Map;

public class Xray extends Module {
    public static Xray I;
    private final Map<BlockGroup, Setting> groups = new EnumMap<>(BlockGroup.class);

    public Xray() {
        super("Xray", "Visual", "Only shows chosen ores");
        I = this;
        for (BlockGroup g : BlockGroup.values()) {
            Setting s = bool(g.label, g.defaultOn);
            s.onChange = () -> { if (enabled) mc.worldRenderer.reload(); };
            groups.put(g, s);
        }
    }
    public static boolean active() { return I != null && I.enabled; }
    public static boolean visible(Block b) {
        BlockGroup g = BlockGroup.of(b);
        if (g != null) return I.groups.get(g).on();
        return b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST || b == Blocks.LAVA || b == Blocks.WATER;
    }
    @Override protected void onEnable() { mc.worldRenderer.reload(); }
    @Override protected void onDisable() { mc.worldRenderer.reload(); }
}
