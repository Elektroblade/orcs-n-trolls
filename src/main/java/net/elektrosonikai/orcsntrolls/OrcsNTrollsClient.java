package net.elektrosonikai.orcsntrolls;

import net.elektrosonikai.orcsntrolls.entity.client.*;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.inventory.CaveTroll1Screen;
import net.elektrosonikai.orcsntrolls.entity.inventory.ModScreenHandlers;
import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.elektrosonikai.orcsntrolls.item.client.MurynstilArmorRenderer;
import net.elektrosonikai.orcsntrolls.particle.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.elektrosonikai.orcsntrolls.block.ModBlocks;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrcsNTrollsClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("orcsntrolls");
    public static final KeyBinding OPEN_TROLL_GUI = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.orcsntrolls.open_troll_gui",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_G,
                    "category.orcsntrolls.troll"
            )
    );
    @Override
    public void onInitializeClient() {
        System.out.println("Initializing OrcsNTrolls Client...");

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TOMATO_CROP, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CORN_CROP, RenderLayer.getCutout());

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DAHLIA, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.POTTED_DAHLIA, RenderLayer.getCutout());

        EntityRendererRegistry.register(ModEntities.PORCUPINE, PorcupineRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.PORCUPINE, PorcupineModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.ORC_SOLDIER_1, OrcSoldier1Renderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.ORC_SOLDIER_1, OrcSoldier1Model::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.URUK_ISEN_1, UrukIsen1Renderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.URUK_ISEN_1, UrukIsen1Model::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.CAVE_TROLL_1, CaveTroll1Renderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.CAVE_TROLL_1, CaveTroll1Model::getTexturedModelData);
        System.out.println("Registering Gorthir...");
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.GORTHIR, GorthirModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.GORTHIR, GorthirRenderer::new);
        EntityRendererRegistry.register(ModEntities.GORTHIR_LASER, GorthirLaserRenderer::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.GORTHIR_SPARK, GorthirSparkParticle.Factory::new);
        System.out.println("Registering Flaming Eye...");
        try {
            LOGGER.info("Registering FlameWheel renderer...");
            EntityRendererRegistry.register(ModEntities.FLAME_WHEEL, (context) -> new FlameWheelRenderer(context));
            LOGGER.info("FlameWheel renderer registered successfully!");
        } catch (Exception e) {
            LOGGER.error("Failed to register FlameWheel renderer!", e);
        }
        try {
            LOGGER.info("Registering FlyingItemEntityRenderer...");
            EntityRendererRegistry.register(ModEntities.DICE_PROJECTILE, FlyingItemEntityRenderer::new);
            LOGGER.info("FlyingItemEntityRenderer registered successfully!");
        } catch (Exception e) {
            LOGGER.error("Failed to register FlyingItemEntityRenderer!", e);
        }
        try {
            LOGGER.info("Registering mod screen handlers...");
            ModScreenHandlers.register();
            ScreenRegistry.register(ModScreenHandlers.CAVE_TROLL_1, CaveTroll1Screen::new);

            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (client.player == null) return;

                // Detect vanilla inventory key press
                if (OPEN_TROLL_GUI.wasPressed()) {
                    System.out.println("inventoryKey detected from client");

                    // Only intercept if riding troll
                    if (client.player.hasVehicle()
                            && client.player.getVehicle() instanceof CaveTroll1Entity) {
                        System.out.println("sending OPEN_TROLL_GUI_PACKET_ID from client");
                        ClientPlayNetworking.send(
                                OrcsNTrolls.OPEN_TROLL_GUI_PACKET_ID,
                                PacketByteBufs.create()
                        );
                    }
                    // else: do NOTHING → vanilla inventory opens normally
                }
            });
            LOGGER.info("Mod screen handlers registered successfully!");
        } catch (Exception e) {
            LOGGER.error("Failed to register mod screen handlers!", e);
        }


        try {
            System.out.println("[DEBUG] Registering Murynstil Armor Renderer...");
            ArmorRenderer.register(
                    new MurynstilArmorRenderer(),
                    ModItems.MURYNSTIL_HELMET,
                    ModItems.MURYNSTIL_CHESTPLATE,
                    ModItems.MURYNSTIL_LEGGINGS,
                    ModItems.MURYNSTIL_BOOTS
            );
            System.out.println("[DEBUG] Murynstil Armor Renderer registered successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[ERROR] Failed to register Murynstil Armor Renderer");
        }


        System.out.println("OrcsNTrolls client initialized successfully");
    }
}
