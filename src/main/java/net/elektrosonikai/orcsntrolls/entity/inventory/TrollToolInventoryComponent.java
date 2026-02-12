package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.minecraft.inventory.EnderChestInventory;

public class TrollToolInventoryComponent {
    private final EnderChestInventory inventory = new EnderChestInventory();

    public EnderChestInventory getInventory() {
        return inventory;
    }
}
