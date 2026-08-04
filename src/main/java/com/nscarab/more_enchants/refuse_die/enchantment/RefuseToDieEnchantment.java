package com.nscarab.more_enchants.refuse_die.enchantment;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * 赖着不死附魔工具类
 * 提供附魔注册表获取和附魔检测功能
 */
public class RefuseToDieEnchantment {

    /**
     * 通过实体的注册表访问获取赖着不死附魔的Holder
     *
     * @param entity 目标实体
     * @return 附魔Holder
     */
    public static Holder<Enchantment> getHolder(LivingEntity entity) {
        Registry<Enchantment> registry = entity.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT);
        return registry.get(NscarabMoreEnchants.id("refuse_to_die"))
                .orElseThrow(() -> new IllegalStateException("Refuse to Die enchantment not found in registry"));
    }

    /**
     * 检查实体是否拥有赖着不死附魔
     *
     * @param entity 目标实体
     * @return 是否拥有附魔
     */
    public static boolean hasEnchantment(LivingEntity entity) {
        return EnchantmentHelper.getEnchantmentLevel(getHolder(entity), entity) > 0;
    }
}