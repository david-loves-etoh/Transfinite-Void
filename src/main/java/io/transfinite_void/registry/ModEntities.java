package io.transfinite_void.registry;

import com.google.common.collect.ImmutableSet;
import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.CrystalHorseEntity;
import io.transfinite_void.entity.CrystalKnightEntity;
import io.transfinite_void.entity.HugeRobotEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;

public final class ModEntities {
	/**
	 * 机械巨人 / Huge Robot — 5 blocks tall, 2.4 blocks wide hitbox.
	 * <p>
	 * Entities are built through the constructor instead of {@code EntityType.Builder}: the builder calls
	 * {@code Util.fetchChoiceType(References.ENTITY_TREE, id)} for the data fixer, which logs
	 * {@code No data fixer registered for …} at startup for every mod entity (mods cannot add to vanilla's data fixer
	 * references). The resulting {@code EntityType} is identical, it simply has no DFU type.
	 */
	public static final EntityType<HugeRobotEntity> HUGE_ROBOT = create("huge_robot", HugeRobotEntity::new,
			MobCategory.MONSTER, EntityDimensions.scalable(2.4F, 5.0F).withEyeHeight(4.6F), 10);

	/** 水晶骑士 / Crystal Knight — a tall knight, 2.4 blocks high. */
	public static final EntityType<CrystalKnightEntity> CRYSTAL_KNIGHT = create("crystal_knight",
			CrystalKnightEntity::new, MobCategory.MONSTER,
			EntityDimensions.scalable(1.2F, 2.4F).withEyeHeight(2.1F), 10);

	/** 水晶战马 / Crystal Horse — horse shaped, 1.6 blocks high. */
	public static final EntityType<CrystalHorseEntity> CRYSTAL_HORSE = create("crystal_horse",
			CrystalHorseEntity::new, MobCategory.MONSTER,
			EntityDimensions.scalable(1.4F, 1.6F).withEyeHeight(1.4F), 10);

	private ModEntities() {
	}

	private static <T extends Entity> EntityType<T> create(String name, EntityType.EntityFactory<T> factory,
			MobCategory category, EntityDimensions dimensions, int trackingRange) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, TransfiniteVoid.id(name),
				new EntityType<>(factory, category, true /* serialize */, true /* summonable */, false /* fireImmune */,
						false /* canSpawnFarFromPlayer */, ImmutableSet.of(), dimensions, 1.0F /* spawnDimensionsScale */,
						trackingRange, 3 /* updateInterval */, FeatureFlags.VANILLA_SET));
	}

	public static void register() {
		// without these the entities throw "No attributes registered" when first spawned
		FabricDefaultAttributeRegistry.register(HUGE_ROBOT, HugeRobotEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_KNIGHT, CrystalKnightEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_HORSE, CrystalHorseEntity.createAttributes());
	}
}
