package dev.cosmic.module;

import dev.cosmic.util.Esp2D;
import net.minecraft.block.entity.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.WorldChunk;

public class StorageEsp extends Module {
    private final Setting radius = num("Chunks", 6, 1, 16, 1);
    public StorageEsp() { super("StorageEsp", "Visual", "Chests, barrels, shulkers etc. through walls"); }

    public static int color(BlockEntity be) {
        if (be instanceof EnderChestBlockEntity) return 0xB04CFF;
        if (be instanceof TrappedChestBlockEntity) return 0xFF4C4C;
        if (be instanceof ChestBlockEntity) return 0xFFB84C;
        if (be instanceof BarrelBlockEntity) return 0xC98A4C;
        if (be instanceof ShulkerBoxBlockEntity) return 0xFF66E0;
        if (be instanceof HopperBlockEntity || be instanceof DispenserBlockEntity) return 0x999999;
        if (be instanceof AbstractFurnaceBlockEntity) return 0x66CCFF;
        return -1;
    }

    @Override public void onHud(DrawContext c) {
        if (mc.options.hudHidden || !Esp2D.begin(c)) return;
        int pcx = mc.player.getChunkPos().x, pcz = mc.player.getChunkPos().z, r = radius.i();
        for (int cx = pcx - r; cx <= pcx + r; cx++) for (int cz = pcz - r; cz <= pcz + r; cz++) {
            WorldChunk ch = mc.world.getChunkManager().getWorldChunk(cx, cz);
            if (ch == null) continue;
            for (BlockEntity be : ch.getBlockEntities().values()) {
                int col = color(be);
                if (col != -1) Esp2D.box(c, new Box(be.getPos()), col);
            }
        }
    }
}
