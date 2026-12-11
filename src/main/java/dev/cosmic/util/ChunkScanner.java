package dev.cosmic.util;

import dev.cosmic.module.StorageEsp;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Scans one chunk per tick and caches how much player-made stuff each chunk holds. Shared by SusChunk, BaseFinder and ChunkRadar. */
public class ChunkScanner {
    public static class Info { public int artificial, storage; public double avgY; }
    public static final int RADIUS = 10;
    private static final Map<Long, Info> MAP = new HashMap<>();
    private static ClientWorld last;
    private static final Set<Block> ARTIFICIAL = Set.of(Blocks.TORCH, Blocks.WALL_TORCH, Blocks.RAIL,
            Blocks.POWERED_RAIL, Blocks.CHEST, Blocks.BARREL, Blocks.FURNACE, Blocks.CRAFTING_TABLE,
            Blocks.HOPPER, Blocks.OBSIDIAN, Blocks.STONE_BRICKS, Blocks.BRICKS, Blocks.COBBLESTONE,
            Blocks.GLASS, Blocks.GLASS_PANE, Blocks.LADDER, Blocks.SMOOTH_STONE, Blocks.OBSERVER,
            Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.REPEATER, Blocks.COMPARATOR, Blocks.LANTERN);

    public static long key(int x, int z) { return (((long) x) << 32) ^ (z & 0xFFFFFFFFL); }
    public static Info get(int x, int z) { return MAP.get(key(x, z)); }
    public static Map<Long, Info> all() { return MAP; }
    public static void clear() { MAP.clear(); }

    private static boolean artificial(BlockState s) {
        return ARTIFICIAL.contains(s.getBlock()) || s.isIn(BlockTags.PLANKS) || s.isIn(BlockTags.DOORS)
                || s.isIn(BlockTags.BEDS) || s.isIn(BlockTags.WOOL) || s.isIn(BlockTags.FENCES);
    }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != last) { MAP.clear(); last = mc.world; }
        int pcx = mc.player.getChunkPos().x, pcz = mc.player.getChunkPos().z;
        for (int r = 0; r <= RADIUS; r++)
            for (int cx = pcx - r; cx <= pcx + r; cx++) for (int cz = pcz - r; cz <= pcz + r; cz++) {
                if (Math.max(Math.abs(cx - pcx), Math.abs(cz - pcz)) != r) continue;
                if (MAP.containsKey(key(cx, cz))) continue;
                WorldChunk ch = mc.world.getChunkManager().getWorldChunk(cx, cz);
                if (ch == null) continue;
                MAP.put(key(cx, cz), scan(ch));
                return;
            }
    }

    private static Info scan(WorldChunk ch) {
        Info info = new Info(); double ySum = 0;
        ChunkSection[] secs = ch.getSectionArray();
        for (int i = 0; i < secs.length; i++) {
            ChunkSection sec = secs[i];
            if (sec == null || sec.isEmpty()) continue;
            int baseY = ch.getBottomY() + i * 16;
            for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++)
                if (artificial(sec.getBlockState(x, y, z))) { info.artificial++; ySum += baseY + y; }
        }
        for (BlockEntity be : ch.getBlockEntities().values()) if (StorageEsp.color(be) != -1) info.storage++;
        info.avgY = info.artificial == 0 ? 64 : ySum / info.artificial;
        return info;
    }
}
