package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobEntityTickMixin {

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

        mob.getNavigation().moveTo(fleeX, mob.getY(), fleeZ, 1.5);
    }
}