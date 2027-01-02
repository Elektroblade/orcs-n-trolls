package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TrollToolStorageState extends PersistentState {
    private static final String INVENTORY_TAG = "TrollInventories";
    private static final String STATE_ID = "troll_tool_storage";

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

    // The one storage shared by all dimensions. Each dimension has its own PersistentStateManager,
    // so always use the Overworld's, as vanilla does for maps (ServerWorld.getMapState).
    public static TrollToolStorageState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager()
                .getOrCreate(TrollToolStorageState::new, TrollToolStorageState::new, STATE_ID);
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

            playerInventories.put(uuid, saveOnChange(inv));
        }
    }

    // The player's real inventory, not a copy. The storage screen and digging both use it, so neither overwrites
    // the other. Changes are saved without any further call.
    public SimpleInventory getInventoryObject(UUID uuid) {
        return playerInventories.computeIfAbsent(uuid, k -> saveOnChange(new SimpleInventory(54)));
    }

    private SimpleInventory saveOnChange(SimpleInventory inventory) {
        inventory.addListener(sender -> this.markDirty());
        return inventory;
    }
}