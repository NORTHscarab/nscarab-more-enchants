package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.playing_possum.PlayingPossumManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 玩家列表注入
 * 玩家未选择【诈尸】而重生或退出时，补做被诈尸暂缓的死亡掉落
 */
@Mixin(PlayerList.class)
public class PlayerListMixin {

    @Inject(method = "respawn", at = @At("HEAD"))
    private void onRespawn(ServerPlayer player, boolean keepEverything, Entity.RemovalReason removalReason,
                           CallbackInfoReturnable<ServerPlayer> cir) {
        PlayingPossumManager.applyDeferredDrops(player);
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void onRemove(ServerPlayer player, CallbackInfo ci) {
        PlayingPossumManager.applyDeferredDrops(player);
    }
}
