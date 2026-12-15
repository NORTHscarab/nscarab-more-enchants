package com.nscarab.more_enchants.client;

import com.nscarab.more_enchants.playing_possum.network.PlayingPossumPayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;

/**
 * Nscarab More Enchants 客户端入口
 * 处理客户端侧的初始化逻辑
 */
public class NscarabMoreEnchantsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 劫后余生的诈尸成功通知：关闭死亡界面并恢复本地玩家状态
        ClientPlayNetworking.registerGlobalReceiver(PlayingPossumPayloads.REVIVED_TYPE, (payload, context) -> {
            Minecraft minecraft = context.client();
            minecraft.execute(() -> {
                LocalPlayer player = minecraft.player;
                if (player != null) {
                    player.deathTime = 0;
                    player.hurtTime = 0;
                    player.setHealth(1.0F);
                }

                // 必须先恢复客户端玩家生命值，再关闭死亡界面：
                // 1.21.11 的 Minecraft.setScreen(null) 在玩家死亡状态下会自动重新打开死亡界面
                if (minecraft.screen instanceof DeathScreen) {
                    minecraft.setScreen(null);
                }
            });
        });
    }
}
