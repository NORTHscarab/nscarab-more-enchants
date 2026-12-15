package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.pressure.handler.PressureEffectTracker;
import com.nscarab.more_enchants.playing_possum.PlayingPossumManager;
import com.nscarab.more_enchants.sleepy.handler.SleepyManager;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 服务器Tick注入
 * 定期清理过期的压力附魔效果数据
 */
@Mixin(MinecraftServer.class)
public class ServerTickMixin {

    /**
     * 在每个服务器tick中清理过期数据
     * 包括逃跑状态、玩家负面效果、伤害历史和免疫状态
     */
    @Inject(method = "tickChildren", at = @At("HEAD"))
    private void onTickChildren(CallbackInfo ci) {
        PressureEffectTracker.cleanup();
        SleepyManager.tick((MinecraftServer) (Object) this);
    }

    /**
     * 服务器关闭前补做被诈尸暂缓的死亡掉落，避免物品随死亡状态一起被保存
     */
    @Inject(method = "stopServer", at = @At("HEAD"))
    private void onStopServer(CallbackInfo ci) {
        PlayingPossumManager.flushDeferredDrops((MinecraftServer) (Object) this);
    }
}
