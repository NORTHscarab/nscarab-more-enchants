package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.mutual_destruction.MutualDestructionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家死亡注入。
 * ServerPlayer 重写了 die 且不调用 LivingEntity.die，因此需要单独监听。
 */
@Mixin(ServerPlayer.class)
public class MutualDestructionServerPlayerMixin {

    @Inject(method = "die", at = @At("HEAD"))
    private void nscarab$onDeath(DamageSource damageSource, CallbackInfo ci) {
        MutualDestructionManager.onDeath((ServerPlayer) (Object) this, damageSource);
    }
}
