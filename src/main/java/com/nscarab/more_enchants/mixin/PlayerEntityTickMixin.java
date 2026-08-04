package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家Tick注入
 * 每个tick检查玩家身上的压力附魔负面效果是否已过期
 */
@Mixin(Player.class)
public class PlayerEntityTickMixin {

    /**
     * 在每个tick中检查玩家负面效果是否过期
     * 若过期则自动移除移动速度和攻击速度的减益修饰符
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        PressureEffectTracker.checkPlayerDebuffExpiry(player);
    }
}