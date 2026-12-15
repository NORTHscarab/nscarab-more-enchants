package com.nscarab.more_enchants;

import com.nscarab.more_enchants.pressure.command.PressureCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nscarab More Enchants 模组主入口
 * 注册压力附魔和赖着不死附魔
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

        // 注册压力附魔指令
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            PressureCommand.register(dispatcher);
        });
    }
}
