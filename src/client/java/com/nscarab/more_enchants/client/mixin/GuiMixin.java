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

/**
 * 血条渲染注入
 * 实现赖着不死附魔的红血/黄血区分显示
 */
@Mixin(Gui.class)
public class GuiMixin {

    /**
     * 生命值倍率
     */
    private static final float HEALTH_MULTIPLIER = 3.0F;

    /**
     * 检查玩家是否处于黄血状态
     * 通过PlayerMixinAccessor接口跨Mixin通信
     */
    private static boolean isInYellowHealth(Player player) {
        if (player == null) {
            return false;
        }
        return ((PlayerMixinAccessor) player).refuseToDie$isInYellowHealth();
    }

    /**
     * 修改最大生命值用于血条渲染
     * 黄血状态下返回0使红血血条不显示；
     * 红血状态下将最大生命值除以3以显示正确的红血格数
     */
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

    /**
     * 修改当前生命值用于红血血条渲染
     * 黄血状态下返回0使红血血条不显示；
     * 红血状态下减去黄血阈值只显示红血部分
     */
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

    /**
     * 修改显示生命值用于红血血条渲染
     * 与modifyCurrentHealth逻辑一致，确保血条显示正确
     */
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

    /**
     * 修改吸收值用于黄血血条渲染
     * 黄血状态下将吸收值设为当前生命值，利用吸收值的黄色显示黄血血条
     */
    @ModifyVariable(method = "renderHearts", at = @At("HEAD"), argsOnly = true, ordinal = 6)
    private int modifyAbsorption(int val, GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
        if (isInYellowHealth(player)) {
            return Mth.ceil(player.getHealth());
        }
        return val;
    }
}