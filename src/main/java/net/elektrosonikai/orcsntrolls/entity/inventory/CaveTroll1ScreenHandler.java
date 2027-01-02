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

        int trollSlots = 3;

        if (index < trollSlots) {
            // Troll → player inventory
            if (!this.insertItem(stack, trollSlots, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // Player → troll inventory
            if (getTroll().canEquipSaddle(stack)) {
                if (!this.insertItem(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (getTroll().canEquipArmor(stack)) {
                if (!this.insertItem(stack, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (getTroll().canEquipTool(stack)) {
                if (!this.insertItem(stack, 2, 3, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setStackNoCallbacks(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }

        return original;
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