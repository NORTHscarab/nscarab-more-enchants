package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.scapegoat.ScapegoatManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 甩锅附魔注入
 * actuallyHurt 在原版确认此次伤害会生效后才会被调用，
 * 在这里修改伤害参数，避免格挡、受伤冷却等被原版拒绝的伤害也触发甩锅
 */
@Mixin(LivingEntity.class)
public class LivingEntityScapegoatMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, index = 3)
    private float nscarab$redirectScapegoatDamage(float damage, ServerLevel level,
                                                  DamageSource damageSource, float originalDamage) {
        return ScapegoatManager.redirectDamage(level, (LivingEntity) (Object) this, damageSource, damage);
    }
}
