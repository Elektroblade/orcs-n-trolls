package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class TrollArmorSlot extends Slot {
    private final CaveTroll1Entity troll;

    public TrollArmorSlot(Inventory inv, int index, int x, int y, CaveTroll1Entity troll) {
        super(inv, index, x, y);
        this.troll = troll;
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return troll.canEquipArmor(stack);
    }

    @Override
    public int getMaxItemCount() {
        return 1;
    }
}
