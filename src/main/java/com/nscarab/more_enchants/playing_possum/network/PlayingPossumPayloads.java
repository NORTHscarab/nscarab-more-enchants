package com.nscarab.more_enchants.playing_possum.network;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

/**
 * 诈尸附魔的网络包定义
 */
public final class PlayingPossumPayloads {

    /**
     * 客户端 -> 服务端：请求在死亡界面选择诈尸
     */
    public static final Type<ReviveRequestPayload> REVIVE_REQUEST_TYPE = new Type<>(
            NscarabMoreEnchants.id("playing_possum_revive_request"));

    /**
     * 服务端 -> 客户端：诈尸成功，关闭死亡界面
     */
    public static final Type<RevivedPayload> REVIVED_TYPE = new Type<>(
            NscarabMoreEnchants.id("playing_possum_revived"));

    public static final ReviveRequestPayload REVIVE_REQUEST = new ReviveRequestPayload();
    public static final RevivedPayload REVIVED = new RevivedPayload();

    private PlayingPossumPayloads() {
    }

    /**
     * 注册网络包类型，需要在客户端和服务端都执行
     */
    public static void register() {
        PayloadTypeRegistry.playC2S().register(REVIVE_REQUEST_TYPE, StreamCodec.unit(REVIVE_REQUEST));
        PayloadTypeRegistry.playS2C().register(REVIVED_TYPE, StreamCodec.unit(REVIVED));
    }

    /**
     * 诈尸请求包
     */
    public record ReviveRequestPayload() implements CustomPacketPayload {
        @Override
        public Type<ReviveRequestPayload> type() {
            return REVIVE_REQUEST_TYPE;
        }
    }

    /**
     * 诈尸成功通知包
     */
    public record RevivedPayload() implements CustomPacketPayload {
        @Override
        public Type<RevivedPayload> type() {
            return REVIVED_TYPE;
        }
    }
}
