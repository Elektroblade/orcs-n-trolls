package net.elektrosonikai.orcsntrolls.mixin.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.elektrosonikai.orcsntrolls.item.client.MurynstilRenderLayers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BufferBuilderStorage.class)
@Environment(EnvType.CLIENT)
public class BufferBuilderStorageMixin {

    @Unique
    private static boolean murynstil$added = false;

    @Inject(
        method = "assignBufferBuilder",
        at = @At("HEAD")
    )
    private static void addGlintTypes(
            Object2ObjectLinkedOpenHashMap<RenderLayer, BufferBuilder> builders,
            RenderLayer layer,
            CallbackInfo ci
    ) {
        if (!murynstil$added) {
            MurynstilRenderLayers.addGlintTypes(builders);
            murynstil$added = true;
        }
    }
}
