package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 生物目标设置注入
 * 阻止正在逃跑的生物重新锁定攻击者为目标
 */
@Mixin(Mob.class)
public class MobEntitySetTargetMixin {

    /**
     * 在生物设置目标时拦截
     * 如果生物正在逃离该玩家，则取消目标设置
     */
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void onSetTarget(LivingEntity target, CallbackInfo ci) {
        if (target instanceof Player player) {
            Mob mob = (Mob) (Object) this;
            if (PressureEffectTracker.isFleeingFrom(mob.getUUID(), player.getUUID())) {
                ci.cancel();
            }
        }
    }
}