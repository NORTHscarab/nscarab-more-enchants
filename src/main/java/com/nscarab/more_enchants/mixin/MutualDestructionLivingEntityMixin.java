package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.mutual_destruction.MutualDestructionManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 非玩家生物的死亡注入：触发天地同寿，并广播其召唤的爆炸造成的非玩家死亡消息。
 */
@Mixin(LivingEntity.class)
public class MutualDestructionLivingEntityMixin {

    @Inject(method = "die", at = @At("HEAD"))
    private void nscarab$onDeath(DamageSource damageSource, CallbackInfo ci) {
        LivingEntity victim = (LivingEntity) (Object) this;
        MutualDestructionManager.onDeath(victim, damageSource);
        MutualDestructionManager.broadcastNonPlayerDeathMessage(victim, damageSource);
    }
}
