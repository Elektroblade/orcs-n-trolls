package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(
            method = "getPossibleEntries",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void allowMurynstilLuckIV(int power, ItemStack stack, boolean treasureAllowed, CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir) {
        List<EnchantmentLevelEntry> list = cir.getReturnValue();

        if (!(stack.getItem() instanceof MurynstilToolItem)) {
            return;
        }

        // Looting IV (swords)
        if (Enchantments.LOOTING.isAcceptableItem(stack)) {
            boolean hasLootingIV = list.stream().anyMatch(e ->
                    e.enchantment == Enchantments.LOOTING && e.level == 4
            );
            if (!hasLootingIV) {
                list.add(new EnchantmentLevelEntry(Enchantments.LOOTING, 4));
            }
        }

        // Fortune IV (tools)
        if (Enchantments.FORTUNE.isAcceptableItem(stack)) {
            boolean hasFortuneIV = list.stream().anyMatch(e ->
                    e.enchantment == Enchantments.FORTUNE && e.level == 4
            );
            if (!hasFortuneIV) {
                list.add(new EnchantmentLevelEntry(Enchantments.FORTUNE, 4));
            }
        }

        // Unbreaking IV (tools)
        if (Enchantments.UNBREAKING.isAcceptableItem(stack)) {
            boolean hasUnbreakingIV = list.stream().anyMatch(e ->
                    e.enchantment == Enchantments.UNBREAKING && e.level == 4
            );
            if (!hasUnbreakingIV) {
                list.add(new EnchantmentLevelEntry(Enchantments.UNBREAKING, 4));
            }
        }

        cir.setReturnValue(list);
    }

    @Inject(
            method = "getLevel",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void murynstil$allowHigherLuckEnchantments(
            Enchantment enchantment,
            ItemStack stack,
            CallbackInfoReturnable<Integer> cir
    ) {
        // Only Murynstil tools
        if (!(stack.getItem() instanceof MurynstilToolItem)) {
            return;
        }

        // Only Fortune or Looting (both backed by LuckEnchantment)
        if (enchantment != Enchantments.FORTUNE
                && enchantment != Enchantments.LOOTING
                && enchantment != Enchantments.UNBREAKING) {
            return;
        }

        // Read actual stored level from NBT
        int storedLevel = EnchantmentHelper
                .get(stack)
                .getOrDefault(enchantment, 0);

        // Bypass vanilla max-level clamp
        if (storedLevel > cir.getReturnValue()) {
            cir.setReturnValue(storedLevel);
        }
    }
}
