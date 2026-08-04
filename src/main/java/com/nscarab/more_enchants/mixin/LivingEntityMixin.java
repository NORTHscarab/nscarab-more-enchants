package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.refuse_die.enchantment.RefuseToDieEnchantment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 生物实体注入
 * 黄血状态下阻止自然回血和外部治疗
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    /**
     * 生命值倍率，赖着不死附魔将生命值提升至3倍
     */
    private static final float HEALTH_MULTIPLIER = 3.0F;

    /**
     * 在治疗时拦截
     * 如果玩家处于黄血状态（生命值低于200%），则阻止所有治疗
     */
    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void preventHealInYellowHealth(float healAmount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player player)) {
            return;
        }
        if (!RefuseToDieEnchantment.hasEnchantment(player)) {
            return;
        }

        float baseMax = player.getMaxHealth() / HEALTH_MULTIPLIER;
        float yellowThreshold = baseMax * 2.0F;

        if (player.getHealth() < yellowThreshold && player.getHealth() > 0.0F) {
            ci.cancel();
        }
    }
}