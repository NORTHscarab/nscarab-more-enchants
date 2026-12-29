package com.nscarab.more_enchants;

import com.nscarab.more_enchants.mutual_destruction.command.MutualDestructionCommand;
import com.nscarab.more_enchants.pressure.command.PressureCommand;
import com.nscarab.more_enchants.playing_possum.PlayingPossumManager;
import com.nscarab.more_enchants.playing_possum.network.PlayingPossumPayloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nscarab More Enchants 模组主入口
 * 注册附魔相关指令、网络包与联动逻辑
 */
public class NscarabMoreEnchants implements ModInitializer {
    /**
     * 模组ID
     */
    public static final String MOD_ID = "nscarab-more-enchants";

    /**
     * 模组日志记录器
     */
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /**
     * 压力附魔注册表键
     */
    public static final ResourceKey<Enchantment> PRESSURE_ENCHANTMENT_KEY = ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "pressure")
    );

    /**
     * 睡着了附魔注册表键
     */
    public static final ResourceKey<Enchantment> SLEEPY_ENCHANTMENT_KEY = ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "sleepy")
    );

    /**
     * 诈尸附魔注册表键
     */
    public static final ResourceKey<Enchantment> PLAYING_POSSUM_ENCHANTMENT_KEY = ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "playing_possum")
    );

    /**
     * 甩锅附魔注册表键
     */
    public static final ResourceKey<Enchantment> SCAPEGOAT_ENCHANTMENT_KEY = ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "scapegoat")
    );

    /**
     * 天地同寿附魔注册表键
     */
    public static final ResourceKey<Enchantment> MUTUAL_DESTRUCTION_ENCHANTMENT_KEY = ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "mutual_destruction")
    );

    /**
     * 创建模组命名空间下的标识符
     *
     * @param path 路径
     * @return 标识符
     */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Nscarab More Enchants loaded!");

        // 注册压力与天地同寿的运行时配置指令
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            PressureCommand.register(dispatcher);
            MutualDestructionCommand.register(dispatcher);
        });

        // 注册诈尸附魔的网络包与服务器接收器
        PlayingPossumPayloads.register();
        ServerPlayNetworking.registerGlobalReceiver(PlayingPossumPayloads.REVIVE_REQUEST_TYPE,
                (payload, context) -> PlayingPossumManager.tryRevive(context.player()));
    }
}
