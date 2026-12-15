package com.nscarab.more_enchants.client.mixin;

import com.nscarab.more_enchants.playing_possum.PlayingPossumEnchantment;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端本地玩家注入
 * LocalPlayer 重写了 tickDeath，必须单独拦截，否则带诈尸附魔的本地玩家
 * 会在死亡界面上被原版移除，诈尸后虽然血量和界面恢复了，却无法移动。
 */
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void nscarab$keepForPlayingPossum(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (self.isDeadOrDying() && PlayingPossumEnchantment.isEligible(self)) {
            ci.cancel();
        }
    }
}
