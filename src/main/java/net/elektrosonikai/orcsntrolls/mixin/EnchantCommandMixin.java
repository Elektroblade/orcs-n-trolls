package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.EnchantCommand;
import net.minecraft.server.command.ServerCommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

@Mixin(EnchantCommand.class)
public abstract class EnchantCommandMixin {

    @Redirect(
        method = "execute",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I"
        )
    )
    private static int murynstil$allowHigherLuckViaCommand(
        Enchantment enchantment,
        ServerCommandSource source,
        Collection<? extends Entity> targets,
        RegistryEntry<Enchantment> enchantmentEntry,
        int level
    ) {
        // Only applies when exactly one target exists
        if (targets.size() == 1) {
            Entity entity = targets.iterator().next();

            if (entity instanceof LivingEntity living) {
                ItemStack stack = living.getMainHandStack();

                if (!stack.isEmpty()
                    && stack.getItem() instanceof MurynstilToolItem)
                {
                    if (enchantment == Enchantments.LOOTING
                     || enchantment == Enchantments.FORTUNE
                     || enchantment == Enchantments.UNBREAKING) {
                        return 4; // Murynstil cap
                    }
                    if (enchantment == Enchantments.SHARPNESS
                            || enchantment == Enchantments.SMITE
                            || enchantment == Enchantments.BANE_OF_ARTHROPODS) {
                        return 6; // Murynstil cap
                    }
                }
            }
        }

        return enchantment.getMaxLevel();
    }
}
