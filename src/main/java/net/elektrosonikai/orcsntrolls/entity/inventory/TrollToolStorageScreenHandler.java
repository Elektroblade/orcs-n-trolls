package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.entity.inventory.TrollToolStorageState;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class TrollToolStorageScreenHandler extends GenericContainerScreenHandler {

    // Constructor
    public TrollToolStorageScreenHandler(int syncId, PlayerInventory playerInventory, SimpleInventory trollInventory) {
        super(ScreenHandlerType.GENERIC_9X6, syncId, playerInventory, trollInventory, 6);
    }

    // Optional helper for opening this screen handler
    public static TrollToolStorageScreenHandler open(int syncId, PlayerInventory playerInventory, SimpleInventory trollInventory) {
        return new TrollToolStorageScreenHandler(syncId, playerInventory, trollInventory);
    }
}
