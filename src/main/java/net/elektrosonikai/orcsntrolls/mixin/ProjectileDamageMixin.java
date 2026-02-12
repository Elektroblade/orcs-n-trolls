package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PersistentProjectileEntity.class)
public abstract class ProjectileDamageMixin {

    @ModifyVariable(
        method = "onEntityHit",
        at = @At("STORE"),
        ordinal = 0
    )
    private float murynstil$crossbowDamage(float damage, EntityHitResult hit) {
        Entity owner = ((PersistentProjectileEntity)(Object)this).getOwner();

        if (owner instanceof LivingEntity living) {
            ItemStack stack = living.getMainHandStack();
            if (stack.isOf(ModItems.MURYNSTIL_CROSSBOW)) {
                return damage + 1.0F;
            }
        }
        return damage;
    }
}
