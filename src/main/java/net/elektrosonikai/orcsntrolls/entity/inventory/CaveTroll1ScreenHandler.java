package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class CaveTroll1ScreenHandler extends ScreenHandler {
    private static final int TROLL_SLOTS = 3;
    private static final int HOTBAR_START = TROLL_SLOTS + 27;

    private final CaveTroll1Entity.CaveTroll1Inventory inventory;

    // SERVER constructor
    public CaveTroll1ScreenHandler(int syncId, PlayerInventory playerInventory, CaveTroll1Entity.CaveTroll1Inventory inventory) {
        super(ModScreenHandlers.CAVE_TROLL_1, syncId); // No ScreenHandlerType needed
        this.inventory = inventory;
        System.out.println("ScreenHandler server constructor reached");

        inventory.onOpen(playerInventory.player);
        addSlots(playerInventory);
    }

    // CLIENT constructor
    public CaveTroll1ScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        super(ModScreenHandlers.CAVE_TROLL_1, syncId); // no ScreenHandlerType needed
        System.out.println("CaveTroll1ScreenHandler client constructor");
        int entityId = buf.readInt();
        Entity entity = MinecraftClient.getInstance().world.getEntityById(entityId);
        if (!(entity instanceof CaveTroll1Entity troll)) {
            throw new IllegalStateException("Expected CaveTroll1Entity for ScreenHandler");
        }
        this.inventory = troll.getInventory();

        System.out.println("client constructor about to call onOpen()");
        inventory.onOpen(playerInventory.player);
        addSlots(playerInventory);
    }

    private void addSlots(PlayerInventory playerInventory) {
        // Troll slots
        this.addSlot(new SaddleSlot(inventory, 0, 8, 18, getTroll()));
        this.addSlot(new TrollArmorSlot(inventory, 1, 26, 18, getTroll()));
        this.addSlot(new TrollToolSlot(inventory, 2, 44, 18, getTroll()));

        // Player inventory
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 50 + 34 + row * 18));
            }
        }

        // Hotbar
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 108 + 34));
        }
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        boolean moved = index < TROLL_SLOTS
                ? this.insertItem(stack, TROLL_SLOTS, this.slots.size(), true)
                : this.moveFromPlayer(stack, index);
        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setStackNoCallbacks(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }

        return original;
    }

    /** Into the troll's slot for this item if that is free. Otherwise between main inventory and hotbar, as in vanilla. */
    private boolean moveFromPlayer(ItemStack stack, int index) {
        for (int i = 0; i < TROLL_SLOTS; i++) {
            Slot trollSlot = this.slots.get(i);
            if (!trollSlot.hasStack() && trollSlot.canInsert(stack)) {
                return this.insertItem(stack, i, i + 1, false);
            }
        }
        return index < HOTBAR_START
                ? this.insertItem(stack, HOTBAR_START, this.slots.size(), false)
                : this.insertItem(stack, TROLL_SLOTS, HOTBAR_START, false);
    }


    @Override
    public boolean canUse(PlayerEntity player) {
        // As for a vanilla horse, but 12 blocks instead of 8, because trolls are so large.
        // The server closes the screen when this turns false.
        return getTroll().isAlive() && getTroll().distanceTo(player) < 12.0F;
    }

    public CaveTroll1Entity getTroll() {
        return inventory.getMyTroll(); // Expose it
    }
}