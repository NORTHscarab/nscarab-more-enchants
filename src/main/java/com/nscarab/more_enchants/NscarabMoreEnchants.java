package com.nscarab.more_enchants;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NscarabMoreEnchants implements ModInitializer {
	public static final String MOD_ID = "nscarab-more-enchants";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<Enchantment> PRESSURE_ENCHANTMENT_KEY = ResourceKey.create(
			net.minecraft.core.registries.Registries.ENCHANTMENT,
			Identifier.fromNamespaceAndPath(MOD_ID, "pressure")
	);

	@Override
	public void onInitialize() {
		LOGGER.info("Nscarab More Enchants loaded!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}