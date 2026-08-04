package com.nscarab.more_enchants.client.mixin;

import com.nscarab.more_enchants.accessor.PlayerMixinAccessor;
import com.nscarab.more_enchants.refuse_die.enchantment.RefuseToDieEnchantment;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public class GuiMixin {

	private static final float HEALTH_MULTIPLIER = 3.0F;

	@ModifyVariable(method = "renderHearts", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float modifyMaxHealth(float val, GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
		if (isInYellowHealth(player)) {
			return 0.0F;
		}
		if (!RefuseToDieEnchantment.hasEnchantment(player)) {
			return val;
		}
		return val / HEALTH_MULTIPLIER;
	}

	@ModifyVariable(method = "renderHearts", at = @At("HEAD"), argsOnly = true, ordinal = 4)
	private int modifyCurrentHealth(int val, GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
		if (isInYellowHealth(player)) {
			return 0;
		}
		if (!RefuseToDieEnchantment.hasEnchantment(player)) {
			return val;
		}
		float baseMax = player.getMaxHealth() / HEALTH_MULTIPLIER;
		int yellowThreshold = Mth.ceil(baseMax * 2.0F);
		return val - yellowThreshold;
	}

	@ModifyVariable(method = "renderHearts", at = @At("HEAD"), argsOnly = true, ordinal = 5)
	private int modifyDisplayHealth(int val, GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
		if (isInYellowHealth(player)) {
			return 0;
		}
		if (!RefuseToDieEnchantment.hasEnchantment(player)) {
			return val;
		}
		float baseMax = player.getMaxHealth() / HEALTH_MULTIPLIER;
		int yellowThreshold = Mth.ceil(baseMax * 2.0F);
		return val - yellowThreshold;
	}

	@ModifyVariable(method = "renderHearts", at = @At("HEAD"), argsOnly = true, ordinal = 6)
	private int modifyAbsorption(int val, GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
		if (isInYellowHealth(player)) {
			return Mth.ceil(player.getHealth());
		}
		return val;
	}

	private static boolean isInYellowHealth(Player player) {
		if (player == null) {
			return false;
		}
		return ((PlayerMixinAccessor) player).refuseToDie$isInYellowHealth();
	}
}