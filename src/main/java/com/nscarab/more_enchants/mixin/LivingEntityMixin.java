package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.refuse_die.enchantment.RefuseToDieEnchantment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

	private static final float HEALTH_MULTIPLIER = 3.0F;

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