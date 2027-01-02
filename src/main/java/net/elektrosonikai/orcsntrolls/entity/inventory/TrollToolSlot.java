package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class TrollToolSlot extends Slot {
    private final CaveTroll1Entity troll;

    public TrollToolSlot(Inventory inv, int index, int x, int y, CaveTroll1Entity troll) {
        super(inv, index, x, y);
        this.troll = troll;
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return troll.canEquipTool(stack);
    }

    @Override
    public int getMaxItemCount() {
        return 1;
    }
}
