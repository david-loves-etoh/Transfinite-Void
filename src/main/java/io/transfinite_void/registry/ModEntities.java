package io.transfinite_void.registry;

import com.google.common.collect.ImmutableSet;
import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.HugeRobotEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;

public final class ModEntities {
	/**
	 * 机械巨人 / Huge Robot — 5 blocks tall, 2.4 blocks wide hitbox.
	 * <p>
	 * Built through the constructor instead of {@code EntityType.Builder}: the builder calls
	 * {@code Util.fetchChoiceType(References.ENTITY_TREE, id)} for the data fixer, which logs
	 * {@code No data fixer registered for huge_robot} at startup for every mod entity (mods cannot add to vanilla's
	 * data fixer references). The resulting {@code EntityType} is identical, it simply has no DFU type.
	 */
	public static final EntityType<HugeRobotEntity> HUGE_ROBOT = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			TransfiniteVoid.id("huge_robot"),
			new EntityType<>(
					HugeRobotEntity::new,
					MobCategory.MONSTER,
					true,   // serialize
					true,   // summonable
					false,  // fireImmune
					false,  // canSpawnFarFromPlayer
					ImmutableSet.of(),
					EntityDimensions.scalable(2.4F, 5.0F).withEyeHeight(4.6F),
					1.0F,   // spawnDimensionsScale
					10,     // clientTrackingRange
					3,      // updateInterval
					FeatureFlags.VANILLA_SET));

	private ModEntities() {
	}

	public static void register() {
		// without this the entity throws "No attributes registered" when first spawned
		FabricDefaultAttributeRegistry.register(HUGE_ROBOT, HugeRobotEntity.createAttributes());
	}
}
