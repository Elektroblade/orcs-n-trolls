package net.elektrosonikai.orcsntrolls.item.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class MurynstilRenderLayers {
    private static final RenderLayer MURYNSTIL_ARMOR_ENTITY_GLINT =
            RenderLayer.of(
                    "murynstil_armor_entity_glint",
                    VertexFormats.POSITION_TEXTURE,
                    VertexFormat.DrawMode.QUADS,
                    256,
                    RenderLayer.MultiPhaseParameters.builder()
                            .program(RenderPhase.ARMOR_ENTITY_GLINT_PROGRAM)
                            .texture(new RenderPhase.Texture(
                                    new Identifier("orcsntrolls", "textures/misc/orange_glint_entity.png"),
                                    true,
                                    false
                            ))
                            .texturing(RenderPhase.ENTITY_GLINT_TEXTURING)
                            .transparency(RenderPhase.GLINT_TRANSPARENCY)
                            .depthTest(RenderPhase.EQUAL_DEPTH_TEST)
                            .writeMaskState(RenderPhase.COLOR_MASK)
                            .cull(RenderPhase.DISABLE_CULLING)
                            .target(RenderPhase.ITEM_ENTITY_TARGET) // ✅ THIS IS THE KEY LINE
                            .layering(RenderPhase.VIEW_OFFSET_Z_LAYERING)
                            .build(false)
            );

    private static final RenderLayer MURYNSTIL_GLINT =
            RenderLayer.of(
                    "murynstil_glint",
                    VertexFormats.POSITION_TEXTURE,
                    VertexFormat.DrawMode.QUADS,
                    256,
                    RenderLayer.MultiPhaseParameters.builder()
                            .program(RenderPhase.GLINT_PROGRAM)
                            .texture(new RenderPhase.Texture(
                                    new Identifier("orcsntrolls", "textures/misc/orange_glint_item.png"),
                                    true,
                                    false
                            ))
                            .writeMaskState(RenderPhase.COLOR_MASK)
                            .cull(RenderPhase.DISABLE_CULLING)
                            .depthTest(RenderPhase.EQUAL_DEPTH_TEST)
                            .transparency(RenderPhase.GLINT_TRANSPARENCY)
                            .texturing(RenderPhase.GLINT_TEXTURING)
                            .build(false)
            );


    public static RenderLayer getMurynstilArmorGlint() {
        return MURYNSTIL_ARMOR_ENTITY_GLINT;
    }

    public static RenderLayer getMurynstilItemGlint() {
        return MURYNSTIL_GLINT;
    }

    /* === REGISTER WITH BUFFER STORAGE === */

    public static void addGlintTypes(
            Object2ObjectLinkedOpenHashMap<RenderLayer, BufferBuilder> builders
    ) {
        if (!builders.containsKey(getMurynstilItemGlint())) {
            builders.put(
                    getMurynstilItemGlint(),
                    new BufferBuilder(getMurynstilItemGlint().getExpectedBufferSize())
            );
        }
    }

}
