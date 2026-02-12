package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TridentEntity.class)
public abstract class TridentEntityMixin {

    @Shadow
    private ItemStack field_7650;

    @ModifyVariable(
            method = "onEntityHit",
            at = @At(value = "STORE"),
            ordinal = 0
    )
    private float orcsntrolls$murynstilTridentDamage(float damage) {
        if (this.field_7650.isOf(ModItems.MURYNSTIL_TRIDENT)) {
            return damage + 1.0F;
        }
        return damage;
    }
}
