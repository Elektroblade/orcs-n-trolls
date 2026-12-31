package net.elektrosonikai.orcsntrolls;

import net.elektrosonikai.orcsntrolls.entity.custom.*;
import net.elektrosonikai.orcsntrolls.entity.inventory.CaveTroll1ScreenHandler;
import net.elektrosonikai.orcsntrolls.entity.inventory.TrollToolStorageScreenHandler;
import net.elektrosonikai.orcsntrolls.entity.inventory.TrollToolStorageState;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.elektrosonikai.orcsntrolls.block.ModBlocks;
import net.elektrosonikai.orcsntrolls.block.entity.ModBlockEntities;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.elektrosonikai.orcsntrolls.particle.ModParticles;
import net.elektrosonikai.orcsntrolls.recipe.ModRecipes;
import net.elektrosonikai.orcsntrolls.sound.ModSounds;
import net.elektrosonikai.orcsntrolls.util.ModCustomTrades;
import net.elektrosonikai.orcsntrolls.util.ModLootTableModifiers;
import net.elektrosonikai.orcsntrolls.villager.ModVillagers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OrcsNTrolls implements ModInitializer {
	public static final String MOD_ID = "orcsntrolls";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Identifier OPEN_TROLL_GUI_PACKET_ID = new Identifier(MOD_ID, "open_troll_gui");
	public static final Identifier OPEN_TROLL_TOOL_STORAGE_PACKET =
			new Identifier("yourmodid", "open_troll_storage");

	// Somewhere in your mod class
	private static final Map<UUID, SimpleInventory> PLAYER_TROLL_TOOL_STORAGE = new HashMap<>();

	// Helper method
	private static SimpleInventory getTrollToolInventory(PlayerEntity player) {
		return PLAYER_TROLL_TOOL_STORAGE.computeIfAbsent(player.getUuid(), uuid -> new SimpleInventory(54));
	}

	private static SimpleInventory loadTrollToolInventory(ServerWorld world, PlayerEntity player) {
		// Get the world persistent state
		// Get or create the persistent state
		TrollToolStorageState state = world.getPersistentStateManager()
				.getOrCreate(
						TrollToolStorageState::new, // constructor from NbtCompound if you have one
						TrollToolStorageState::new, // supplier for creating a new empty state
						"troll_tool_storage"
				);

		// If it didn't exist yet, create a new one
		if (state == null) {
			state = new TrollToolStorageState();
			world.getPersistentStateManager().set("troll_tool_storage", state);
		}


		// Get or create the inventory for this player UUID
		NbtList invTagList = state.getInventory(player.getUuid());

		SimpleInventory inventory = new SimpleInventory(54); // 9x6 slots

		for (int i = 0; i < inventory.size(); i++) {
			if (i < invTagList.size()) {
				NbtCompound slotTag = invTagList.getCompound(i);
				inventory.setStack(i, ItemStack.fromNbt(slotTag));
			}
		}

		return inventory;
	}

	@Override
	public void onInitialize() {
		ModEntities.registerModEntities();

		ModItems.registerModItems();

		ModBlocks.registerModBlocks();

		ModLootTableModifiers.modifyLootTables();
		ModCustomTrades.registerCustomTrades();

		ModVillagers.registerVillagers();
		ModSounds.registerSounds();
		ModParticles.registerParticles();

		ModBlockEntities.registerBlockEntities();

		ModRecipes.registerRecipes();

		FuelRegistry.INSTANCE.add(ModItems.COAL_BRIQUETTE, 200);
		FabricDefaultAttributeRegistry.register(ModEntities.PORCUPINE, PorcupineEntity.createPorcupineAttributes());

		FabricDefaultAttributeRegistry.register(ModEntities.ORC_SOLDIER_1, OrcSoldier1Entity.createOrcSoldier1Attributes());
		FabricDefaultAttributeRegistry.register(ModEntities.URUK_ISEN_1, UrukIsen1Entity.createOrcSoldier1Attributes());
		FabricDefaultAttributeRegistry.register(ModEntities.CAVE_TROLL_1, CaveTroll1Entity.createCaveTroll1Attributes());
		FabricDefaultAttributeRegistry.register(ModEntities.GORTHIR, GorthirEntity.createGorthirAttributes());

		ServerPlayNetworking.registerGlobalReceiver(
				OPEN_TROLL_GUI_PACKET_ID,
				(server, player, handler, buf, responseSender) -> {

					server.execute(() -> {
						if (!player.isAlive()) return;

						if (!(player.getVehicle() instanceof CaveTroll1Entity troll)) return;
						if (!troll.isAlive()) return;
						if (!troll.isTamedCustom()) return;

						// Distance safety check (important!)
						if (player.squaredDistanceTo(troll) > 64.0D) return;

						System.out.println("server received OPEN_TROLL_GUI_PACKET_ID from client. openHandledScreen()...");

						player.openHandledScreen(troll);
					});
				}
		);
		ServerPlayNetworking.registerGlobalReceiver(
				OPEN_TROLL_TOOL_STORAGE_PACKET,
				(server, player, handler, buf, responseSender) -> {
					server.execute(() -> {
						// SECURITY CHECK: only allow opening from troll GUI
						if (!(player.currentScreenHandler instanceof CaveTroll1ScreenHandler)) {
							return;
						}

						// Get the persistent inventory for this player
						SimpleInventory inv = loadTrollToolInventory((ServerWorld) player.getWorld(), player);

						// Open the GUI
						player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
								(syncId, pInv, playerEntity) -> new TrollToolStorageScreenHandler(syncId, pInv, inv),
								Text.literal("Troll Storage")
						));

					});
				}
		);

		System.out.println("OrcsNTrolls server initialized successfully");
	}
}