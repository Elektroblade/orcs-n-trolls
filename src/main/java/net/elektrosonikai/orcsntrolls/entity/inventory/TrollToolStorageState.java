package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TrollToolStorageState extends PersistentState {
    private static final String INVENTORY_TAG = "TrollInventories";

    // Map of player UUID -> their ItemStacks
    private final Map<UUID, SimpleInventory> playerInventories = new HashMap<>();

    // Constructor for loading from disk
    public TrollToolStorageState(NbtCompound nbt) {
        super();
        readNbt(nbt);
    }

    // Constructor for creating a new empty state
    public TrollToolStorageState() {
        super();
    }

    // Load from NBT
    public static TrollToolStorageState fromNbt(NbtCompound nbt) {
        TrollToolStorageState state = new TrollToolStorageState();
        if (nbt.contains(INVENTORY_TAG)) {
            for (String key : nbt.getKeys()) {
                UUID uuid = UUID.fromString(key);
                NbtCompound invTag = nbt.getCompound(key);
                SimpleInventory inv = new SimpleInventory(new ItemStack[54]);
                for (int i = 0; i < 54; i++) {
                    String slotKey = "Slot" + i;
                    if (invTag.contains(slotKey)) {
                        inv.setStack(i, ItemStack.fromNbt(invTag.getCompound(slotKey)));
                    }
                }
                state.playerInventories.put(uuid, inv);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound playersTag = new NbtCompound();

        for (Map.Entry<UUID, SimpleInventory> entry : playerInventories.entrySet()) {
            UUID uuid = entry.getKey();
            SimpleInventory inv = entry.getValue();

            NbtCompound invTag = new NbtCompound();
            for (int i = 0; i < inv.size(); i++) {
                if (!inv.getStack(i).isEmpty()) {
                    invTag.put("Slot" + i, inv.getStack(i).writeNbt(new NbtCompound()));
                }
            }

            playersTag.put(uuid.toString(), invTag);
        }

        nbt.put("players", playersTag);
        return nbt;
    }

    private void readNbt(NbtCompound nbt) {
        NbtCompound playersTag = nbt.getCompound("players");
        for (String key : playersTag.getKeys()) {
            UUID uuid = UUID.fromString(key);
            NbtCompound invTag = playersTag.getCompound(key);
            SimpleInventory inv = new SimpleInventory(54);
            for (int i = 0; i < inv.size(); i++) {
                if (invTag.contains("Slot" + i)) {
                    inv.setStack(i, ItemStack.fromNbt(invTag.getCompound("Slot" + i)));
                }
            }

            playerInventories.put(uuid, inv);
        }
    }

    // Get a player's inventory as a simple Inventory wrapper
    // Get a player's inventory as NbtList for saving
    public NbtList getInventory(UUID uuid) {
        SimpleInventory inventory = playerInventories.get(uuid);
        if (inventory == null) {
            inventory = new SimpleInventory(54);
            playerInventories.put(uuid, inventory);
        }

        NbtList list = new NbtList();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            NbtCompound slotTag = stack.writeNbt(new NbtCompound());
            list.add(slotTag);
        }

        return list;
    }

    public void setInventory(UUID uuid, SimpleInventory inv) {
        playerInventories.put(uuid, inv);
        this.markDirty();
    }

    // Direct access to the SimpleInventory if you want
    public SimpleInventory getInventoryObject(UUID uuid) {
        return playerInventories.computeIfAbsent(uuid, k -> new SimpleInventory(54));
    }
}