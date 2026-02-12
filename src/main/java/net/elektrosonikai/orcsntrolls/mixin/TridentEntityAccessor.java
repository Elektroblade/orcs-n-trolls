package net.elektrosonikai.orcsntrolls.mixin;

import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor for the private trident stack field in TridentEntity.
 * This is used to provide the ItemStack to MurynstilRenderContext.
 */
@Mixin(TridentEntity.class)
public interface TridentEntityAccessor {

    @Accessor("tridentStack")
    ItemStack getTridentStack();
}
