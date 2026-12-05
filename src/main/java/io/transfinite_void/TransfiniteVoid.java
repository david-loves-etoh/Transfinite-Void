package io.transfinite_void;

import io.transfinite_void.config.ModConfig;
import io.transfinite_void.event.GearEffectHandler;
import io.transfinite_void.event.OreRealmPortalHandler;
import io.transfinite_void.registry.ModArmorMaterials;
import io.transfinite_void.registry.ModBlocks;
import io.transfinite_void.registry.ModCreativeTab;
import io.transfinite_void.registry.ModEffects;
import io.transfinite_void.registry.ModEntities;
import io.transfinite_void.registry.ModItems;
import io.transfinite_void.registry.ModPotions;
import io.transfinite_void.util.AttributeCaps;
import io.transfinite_void.worldgen.OreRealmChunkGenerator;
import net.fabricmc.api.ModInitializer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransfiniteVoid implements ModInitializer {
	public static final String MOD_ID = "transfinite_void";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Registration order matters: effects and materials must exist before the
		// items that reference them, and the creative tab must come last.
		ModConfig.load();
		ModEffects.register();
		ModArmorMaterials.register();
		ModEntities.register();
		ModBlocks.register();
		ModPotions.register();
		ModItems.register();
		ModCreativeTab.register();
		GearEffectHandler.register();
		OreRealmPortalHandler.register();
		// Armour is capped at 30 points by vanilla, which the later tiers exceed by far.
		AttributeCaps.widen();

		// 矿域 dimension: its chunk generator is referenced by data/transfinite_void/dimension/ore_realm.json.
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, TransfiniteVoid.id("ore_realm"),
				OreRealmChunkGenerator.CODEC);

		LOGGER.info("Transfinite Void loaded.");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
