package com.nscarab.more_enchants.playing_possum;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * 诈尸附魔工具类
 * 提供附魔获取与穿戴检测功能
 */
public final class PlayingPossumEnchantment {

    private PlayingPossumEnchantment() {
    }

    /**
     * 获取当前世界注册表中的诈尸附魔
     *
     * @param player 玩家
     * @return 附魔Holder，未找到时返回null
     */
    public static Holder<Enchantment> getHolder(Player player) {
        Registry<Enchantment> registry = player.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT);
        return registry.get(NscarabMoreEnchants.PLAYING_POSSUM_ENCHANTMENT_KEY).orElse(null);
    }

    /**
     * 检查玩家是否正在头盔槽穿戴带有诈尸附魔的头盔
     *
     * @param player 玩家
     * @return 是否满足触发条件
     */
    public static boolean isEligible(Player player) {
        if (player.isSpectator()) {
            return false;
        }

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()) {
            return false;
        }

        Holder<Enchantment> holder = getHolder(player);
        return holder != null && EnchantmentHelper.getItemEnchantmentLevel(holder, helmet) > 0;
    }
}
