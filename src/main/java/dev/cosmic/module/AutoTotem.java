package dev.cosmic.module;

import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private final Setting delay = num("Delay", 2, 0, 10, 1);
    private int wait;

    public AutoTotem() { super("AutoTotem", "Combat", "Keeps a totem in your offhand"); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) { wait = 0; return; }
        if (++wait <= delay.i()) return;
        for (Slot s : p.playerScreenHandler.slots) {
            if (s.id < 9 || s.id > 44) continue;
            if (s.getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, s.id, 40, SlotActionType.SWAP, p);
                wait = 0;
                return;
            }
        }
    }
}
