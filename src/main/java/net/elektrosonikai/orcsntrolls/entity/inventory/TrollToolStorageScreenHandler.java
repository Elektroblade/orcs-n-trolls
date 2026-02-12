package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.entity.inventory.TrollToolStorageState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class TrollToolStorageScreenHandler extends GenericContainerScreenHandler {

    private final SimpleInventory trollInventory;

    // Constructor
    public TrollToolStorageScreenHandler(int syncId, PlayerInventory playerInventory, SimpleInventory trollInventory) {
        super(ScreenHandlerType.GENERIC_9X6, syncId, playerInventory, trollInventory, 6);
        this.trollInventory = trollInventory;
    }

    // Override onClosed to save inventory
    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);

        if (!player.getWorld().isClient) {
            ServerWorld world = (ServerWorld) player.getWorld();
            TrollToolStorageState state = world.getPersistentStateManager()
                    .getOrCreate(
                            TrollToolStorageState::new,
                            TrollToolStorageState::new,
                            "troll_tool_storage"
                    );

            state.setInventory(player.getUuid(), trollInventory); // saves automatically marks dirty
        }
    }

    // Optional helper for opening this screen handler
    public static TrollToolStorageScreenHandler open(int syncId, PlayerInventory playerInventory, SimpleInventory trollInventory) {
        return new TrollToolStorageScreenHandler(syncId, playerInventory, trollInventory);
    }
}
