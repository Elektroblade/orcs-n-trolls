package net.elektrosonikai.orcsntrolls.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class EnchantmentMaxLevelMixin {

    @Inject(method = "getMaxLevel", at = @At("HEAD"), cancellable = true)
    private void murynstil$raiseMaxLevel(CallbackInfoReturnable<Integer> cir) {
        Enchantment self = (Enchantment)(Object)this;
        if (self == Enchantments.LOOTING
                || self == Enchantments.FORTUNE
                || self == Enchantments.UNBREAKING
                || self == Enchantments.RESPIRATION
                || self == Enchantments.DEPTH_STRIDER
                || self == Enchantments.SOUL_SPEED
                || self == Enchantments.SWIFT_SNEAK
                || self == Enchantments.FROST_WALKER
                || self == Enchantments.LOYALTY
                || self == Enchantments.LUCK_OF_THE_SEA
                || self == Enchantments.LURE
                || self == Enchantments.QUICK_CHARGE
                || self == Enchantments.RIPTIDE
                || self == Enchantments.SWEEPING
                || self == Enchantments.THORNS) {
            cir.setReturnValue(4);
        }
        else if (self == Enchantments.SHARPNESS
                || self == Enchantments.SMITE
                || self == Enchantments.BANE_OF_ARTHROPODS
                || self == Enchantments.POWER
                || self == Enchantments.IMPALING
                || self == Enchantments.EFFICIENCY) {
            cir.setReturnValue(6);
        }
        else if (self == Enchantments.FEATHER_FALLING
                || self == Enchantments.PROTECTION
                || self == Enchantments.FIRE_PROTECTION
                || self == Enchantments.PROJECTILE_PROTECTION
                || self == Enchantments.BLAST_PROTECTION
                || self == Enchantments.PIERCING) {
            cir.setReturnValue(5);
        }
        else if (self == Enchantments.FIRE_ASPECT
                || self == Enchantments.KNOCKBACK
                || self == Enchantments.PUNCH) {
            cir.setReturnValue(3);
        }
    }

    @Inject(method = "isAcceptableItem", at = @At("HEAD"), cancellable = true)
    private void murynstil$allowOnMurynstil(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Enchantment self = (Enchantment)(Object)this;
        if ((self == Enchantments.LOOTING
                || self == Enchantments.UNBREAKING
                || self == Enchantments.FIRE_ASPECT
                || self == Enchantments.SHARPNESS
                || self == Enchantments.SMITE
                || self == Enchantments.BANE_OF_ARTHROPODS
                || self == Enchantments.POWER
                || self == Enchantments.IMPALING
                || self == Enchantments.KNOCKBACK)
                && stack.getItem() instanceof MurynstilToolItem) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getMinPower", at = @At("HEAD"), cancellable = true)
    private void murynstil$getMinPower(int level, CallbackInfoReturnable<Integer> cir) {
        Enchantment self = (Enchantment)(Object)this;
        if ((self == Enchantments.LOOTING
                || self == Enchantments.FORTUNE
                || self == Enchantments.UNBREAKING
                || self == Enchantments.RESPIRATION
                || self == Enchantments.DEPTH_STRIDER
                || self == Enchantments.SOUL_SPEED
                || self == Enchantments.SWIFT_SNEAK
                || self == Enchantments.FROST_WALKER
                || self == Enchantments.LOYALTY
                || self == Enchantments.LUCK_OF_THE_SEA
                || self == Enchantments.LURE
                || self == Enchantments.QUICK_CHARGE
                || self == Enchantments.RIPTIDE
                || self == Enchantments.SWEEPING
                || self == Enchantments.THORNS) && level == 4) {
            cir.setReturnValue(41); // slightly above vanilla III min power (vanilla III min power is 31)
        }
    }

    @Inject(method = "getMaxPower", at = @At("HEAD"), cancellable = true)
    private void murynstil$getMaxPower(int level, CallbackInfoReturnable<Integer> cir) {
        Enchantment self = (Enchantment)(Object)this;
        if (((self == Enchantments.LOOTING
                || self == Enchantments.FORTUNE
                || self == Enchantments.UNBREAKING
                || self == Enchantments.RESPIRATION
                || self == Enchantments.DEPTH_STRIDER
                || self == Enchantments.SOUL_SPEED
                || self == Enchantments.SWIFT_SNEAK
                || self == Enchantments.FROST_WALKER
                || self == Enchantments.LOYALTY
                || self == Enchantments.LUCK_OF_THE_SEA
                || self == Enchantments.LURE
                || self == Enchantments.QUICK_CHARGE
                || self == Enchantments.RIPTIDE
                || self == Enchantments.SWEEPING
                || self == Enchantments.THORNS) && level == 4)
                || ((self == Enchantments.SHARPNESS
                || self == Enchantments.SMITE
                || self == Enchantments.BANE_OF_ARTHROPODS
                || self == Enchantments.POWER
                || self == Enchantments.IMPALING
                || self == Enchantments.EFFICIENCY) && level == 6)
                || ((self == Enchantments.FEATHER_FALLING
                || self == Enchantments.PROTECTION
                || self == Enchantments.FIRE_PROTECTION
                || self == Enchantments.PROJECTILE_PROTECTION
                || self == Enchantments.BLAST_PROTECTION
                || self == Enchantments.PIERCING) && level == 5)
                || ((self == Enchantments.FIRE_ASPECT
                || self == Enchantments.KNOCKBACK
                || self == Enchantments.PUNCH) && level == 3)) {
            cir.setReturnValue(50); // slightly above vanilla III max power (vanilla III max power is 50)
        }
    }

}
