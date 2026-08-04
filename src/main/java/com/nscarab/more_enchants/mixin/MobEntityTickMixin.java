package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 生物Tick注入
 * 控制逃跑生物的行为逻辑：清除攻击者目标并控制逃跑方向
 */
@Mixin(Mob.class)
public class MobEntityTickMixin {

    /**
     * 在每个tick中检查生物是否需要逃跑
     * 如果生物处于逃跑状态，则清除攻击者目标并使其向远离攻击者方向移动
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (mob.level().isClientSide()) return;

        if (!PressureEffectTracker.isFleeing(mob.getUUID())) return;

        var attackerUuid = PressureEffectTracker.getFleeingAttacker(mob.getUUID());
        if (attackerUuid == null) return;

        Level level = mob.level();
        var attacker = level.getPlayerByUUID(attackerUuid);
        if (attacker == null) return;

        LivingEntity currentTarget = mob.getTarget();
        if (currentTarget != null && currentTarget.getUUID().equals(attackerUuid)) {
            mob.setTarget(null);
        }

        double fleeX = mob.getX() + (mob.getX() - attacker.getX());
        double fleeZ = mob.getZ() + (mob.getZ() - attacker.getZ());

        mob.getNavigation().moveTo(fleeX, mob.getY(), fleeZ, PressureEffectTracker.getFleeSpeed());
    }
}