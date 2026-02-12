package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin {

    /*
     * ---------------------------------------
     * Allow Murynstil Looting/Fortune IV
     * ---------------------------------------
     */
    @Redirect(
            method = "updateResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I"
            )
    )
    private int murynstil$allowHigherLuckLevels(Enchantment enchantment) {
        AnvilScreenHandler self = (AnvilScreenHandler)(Object)this;

        ItemStack base = self.getSlot(AnvilScreenHandler.INPUT_1_ID).getStack();
        ItemStack addition = self.getSlot(AnvilScreenHandler.INPUT_2_ID).getStack();

        boolean murynstilInvolved =
                !base.isEmpty() && (base.getItem() instanceof MurynstilToolItem
                        || addition.getItem() instanceof MurynstilToolItem);

        boolean bookInvolved =
                !base.isEmpty() && ((base.isOf(Items.BOOK)
                        || base.isOf(Items.ENCHANTED_BOOK)
                        || base.getItem() instanceof MurynstilToolItem
                        || base.getItem() instanceof MurynstilArmorItem))
                        && (addition.isOf(Items.BOOK)
                        || addition.isOf(Items.ENCHANTED_BOOK));

        if (murynstilInvolved || bookInvolved)
        {
            if (enchantment == Enchantments.LOOTING
                    || enchantment == Enchantments.FORTUNE
                    || enchantment == Enchantments.UNBREAKING
                    || enchantment == Enchantments.RESPIRATION
                    || enchantment == Enchantments.DEPTH_STRIDER
                    || enchantment == Enchantments.SOUL_SPEED
                    || enchantment == Enchantments.SWIFT_SNEAK
                    || enchantment == Enchantments.FROST_WALKER
                    || enchantment == Enchantments.LOYALTY
                    || enchantment == Enchantments.LUCK_OF_THE_SEA
                    || enchantment == Enchantments.LURE
                    || enchantment == Enchantments.QUICK_CHARGE
                    || enchantment == Enchantments.RIPTIDE
                    || enchantment == Enchantments.SWEEPING
                    || enchantment == Enchantments.THORNS) {
                return 4; // Murynstil cap
            }
            if (enchantment == Enchantments.SHARPNESS
                    || enchantment == Enchantments.SMITE
                    || enchantment == Enchantments.BANE_OF_ARTHROPODS
                    || enchantment == Enchantments.POWER
                    || enchantment == Enchantments.IMPALING
                    || enchantment == Enchantments.EFFICIENCY) {
                return 6; // Murynstil cap
            }
            if (enchantment == Enchantments.FEATHER_FALLING
                    || enchantment == Enchantments.PROTECTION
                    || enchantment == Enchantments.FIRE_PROTECTION
                    || enchantment == Enchantments.PROJECTILE_PROTECTION
                    || enchantment == Enchantments.BLAST_PROTECTION
                    || enchantment == Enchantments.PIERCING)
            {
                return 5;
            }
            if (enchantment == Enchantments.FIRE_ASPECT
                    || enchantment == Enchantments.KNOCKBACK
                    || enchantment == Enchantments.PUNCH)
            {
                return 3;
            }
        }

        return enchantment.getMaxLevel();
    }

    /*
     * ---------------------------------------
     * Remove "Too Expensive" anvil cap
     * ---------------------------------------
     */
    @Redirect(
            method = "updateResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/screen/Property;get()I",
                    ordinal = 1
            )
    )
    private int murynstil$removeTooExpensive(Property property) {
        return Math.min(property.get(), 39);
    }

    @Shadow private int repairItemUsage;

    @Redirect(
            method = "updateResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/screen/AnvilScreenHandler;getNextCost(I)I"
            )
    )
    private int murynstil$noRepairPenaltyOnRepair(int cost) {
        // If this operation was a material repair, do not increase prior work penalty
        if (this.repairItemUsage > 0) {
            return cost;
        }
        return AnvilScreenHandler.getNextCost(cost);
    }

    @Shadow private Property levelCost;

    @Inject(
            method = "updateResult",
            at = @At("TAIL")
    )
    private void murynstil$fixedRepairXpCost(CallbackInfo ci) {
        // If this was a material repair, force XP cost to 2
        if (this.repairItemUsage > 0) {
            this.levelCost.set(2);
        }
    }
}