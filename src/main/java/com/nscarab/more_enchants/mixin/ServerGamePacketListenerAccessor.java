package com.nscarab.more_enchants.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 服务端游戏包监听器访问器
 * 用于在诈尸后恢复死亡时暂停的区块加载
 */
@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerAccessor {

    @Invoker("restartClientLoadTimerAfterRespawn")
    void nscarab$restartClientLoadTimerAfterRespawn();

    @Invoker("markClientLoaded")
    void nscarab$markClientLoaded();
}
