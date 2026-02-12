package net.elektrosonikai.orcsntrolls.item.core;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.item.client.MurynstilRenderLayers;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.DyeColor;

@Environment(EnvType.CLIENT)
public class OrcsNTrollsItemCore {
    private static ItemStack currentStack;

    public static void setTargetStack(ItemStack stack) {
        if (stack.getItem() instanceof MurynstilToolItem
                || stack.getItem() instanceof MurynstilArmorItem) {
            currentStack = stack;
        } else {
            currentStack = null;
        }
    }

    private static boolean isMurynstil(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && (stack.getItem() instanceof MurynstilToolItem
                || stack.getItem() instanceof MurynstilArmorItem);
    }
    public static boolean isMurynstil() {
        return currentStack != null && (currentStack.getItem() instanceof MurynstilToolItem
                || currentStack.getItem() instanceof MurynstilArmorItem);
    }

    public static RenderLayer getItemGlint() {
        return isMurynstil(currentStack)
                ? MurynstilRenderLayers.getMurynstilItemGlint()
                : RenderLayer.getGlint();
    }

    public static RenderLayer getEntityGlint() {
        return isMurynstil(currentStack)
                ? MurynstilRenderLayers.getMurynstilArmorGlint()
                : RenderLayer.getEntityGlint();
    }

    public static RenderLayer getDirectGlint() {
        return isMurynstil(currentStack)
                ? MurynstilRenderLayers.getMurynstilItemGlint()
                : RenderLayer.getDirectGlint();
    }

    public static RenderLayer getArmorGlint() {
        return isMurynstil(currentStack)
                ? MurynstilRenderLayers.getMurynstilArmorGlint()
                : RenderLayer.getArmorGlint();
    }
}
