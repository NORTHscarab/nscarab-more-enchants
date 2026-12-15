package com.nscarab.more_enchants.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 生物死亡掉落方法访问器
 * 用于在诈尸选择重生或退出时补做被暂缓的死亡掉落
 */
@Mixin(LivingEntity.class)
public interface LivingEntityLootAccessor {

    @Invoker("dropAllDeathLoot")
    void nscarab$dropAllDeathLoot(ServerLevel level, DamageSource damageSource);
}
