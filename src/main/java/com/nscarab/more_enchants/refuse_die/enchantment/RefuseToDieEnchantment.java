package com.nscarab.more_enchants.refuse_die.enchantment;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class RefuseToDieEnchantment {

	public static Holder<Enchantment> getHolder(LivingEntity entity) {
		Registry<Enchantment> registry = entity.level().registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT);
		return registry.get(NscarabMoreEnchants.id("refuse_to_die"))
				.orElseThrow(() -> new IllegalStateException("Refuse to Die enchantment not found in registry"));
	}

	public static boolean hasEnchantment(LivingEntity entity) {
		return EnchantmentHelper.getEnchantmentLevel(getHolder(entity), entity) > 0;
	}
}