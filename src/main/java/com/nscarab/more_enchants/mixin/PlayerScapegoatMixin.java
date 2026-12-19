package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.scapegoat.ScapegoatManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 甩锅附魔的玩家注入
 * Player 重写了 actuallyHurt 且不调用 super，需要单独注入
 */
@Mixin(Player.class)
public class PlayerScapegoatMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, index = 3)
    private float nscarab$redirectScapegoatDamage(float damage, ServerLevel level,
                                                  DamageSource damageSource, float originalDamage) {
        return ScapegoatManager.redirectDamage(level, (Player) (Object) this, damageSource, damage);
    }
}
