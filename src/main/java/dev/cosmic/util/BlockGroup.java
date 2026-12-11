package dev.cosmic.util;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import java.util.HashMap;
import java.util.Map;

public enum BlockGroup {
    DIAMOND("Diamond", 0x4CFFFF, true, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE),
    EMERALD("Emerald", 0x4CFF4C, true, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE),
    GOLD("Gold", 0xFFD700, true, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE),
    IRON("Iron", 0xE0B090, false, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE),
    COAL("Coal", 0x777777, false, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE),
    REDSTONE("Redstone", 0xFF2020, false, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE),
    LAPIS("Lapis", 0x3355FF, false, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE),
    COPPER("Copper", 0xE07A3A, false, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE),
    QUARTZ("Quartz", 0xF0F0F0, false, Blocks.NETHER_QUARTZ_ORE),
    DEBRIS("Debris", 0x8B4A2B, true, Blocks.ANCIENT_DEBRIS),
    SPAWNER("Spawner", 0xFF00FF, true, Blocks.SPAWNER);

    public final String label; public final int color; public final boolean defaultOn; public final Block[] blocks;
    private static final Map<Block, BlockGroup> LOOKUP = new HashMap<>();
    static { for (BlockGroup g : values()) for (Block b : g.blocks) LOOKUP.put(b, g); }

    BlockGroup(String label, int color, boolean defaultOn, Block... blocks) {
        this.label = label; this.color = color; this.defaultOn = defaultOn; this.blocks = blocks;
    }
    public static BlockGroup of(Block b) { return LOOKUP.get(b); }
}
