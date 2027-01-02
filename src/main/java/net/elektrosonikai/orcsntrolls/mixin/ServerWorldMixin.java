package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.entity.dig.TrollDigDrops;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hands block drops and break effects to {@link TrollDigDrops} while a troll digs. Does nothing otherwise. */
@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true)
    private void orcsntrolls$catchDigDrops(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (TrollDigDrops.catchEntity((ServerWorld) (Object) this, entity)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "syncWorldEvent", at = @At("HEAD"), cancellable = true)
    private void orcsntrolls$catchDigEffects(PlayerEntity player, int eventId, BlockPos pos, int data, CallbackInfo ci) {
        if (TrollDigDrops.catchEffect((ServerWorld) (Object) this, eventId, pos, data)) {
            ci.cancel();
        }
    }
}
