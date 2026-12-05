package io.transfinite_void.entity;

import io.transfinite_void.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

/**
 * 机械巨人 / Huge Robot — a 5-block-tall armoured boss (see {@code docs/boss.md}).
 * <p>
 * 1800 health, 25 armour / 10 melee while dry, 5 armour / 2 melee and triple damage taken in a weakening liquid
 * (always water; lava and modded fluids only when {@code lavaCanNerf} / {@code otherLiquidsCanNerf} are enabled in
 * {@code config/transfinite_void.json}). Its boss bar is drawn client side in {@code #64EEFE}
 * ({@code BossHealthOverlayMixin}), which vanilla's fixed {@code BossBarColor} palette cannot express.
 */
public class HugeRobotEntity extends Monster {
	/** Boss bar title; the client mixin matches on this exact key. */
	public static final String BOSS_BAR_KEY = "entity.transfinite_void.huge_robot";
	public static final Component BOSS_BAR_NAME = Component.translatable(BOSS_BAR_KEY);

	public static final float MAX_HEALTH = 1800.0F;
	public static final double ARMOR_ON_LAND = 25.0D;
	public static final double ARMOR_IN_WATER = 5.0D;
	public static final double ATTACK_ON_LAND = 10.0D;
	public static final double ATTACK_IN_WATER = 2.0D;
	/** In water the robot takes three times the damage. */
	public static final float WATER_DAMAGE_MULTIPLIER = 3.0F;

	private final ServerBossEvent bossEvent = new ServerBossEvent(BOSS_BAR_NAME,
			BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);

	public HugeRobotEntity(EntityType<? extends HugeRobotEntity> type, Level level) {
		super(type, level);
		this.xpReward = 500;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH)
				.add(Attributes.ARMOR, ARMOR_ON_LAND)
				.add(Attributes.ARMOR_TOUGHNESS, 10.0D)
				.add(Attributes.ATTACK_DAMAGE, ATTACK_ON_LAND)
				.add(Attributes.MOVEMENT_SPEED, 0.27D)
				.add(Attributes.FOLLOW_RANGE, 48.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
				.add(Attributes.STEP_HEIGHT, 1.5D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level().isClientSide()) {
			this.updateLiquidAttributes();
			this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (amount > 0.0F && this.isNerfingLiquid()) {
			amount *= WATER_DAMAGE_MULTIPLIER;
		}

		return super.hurt(source, amount);
	}

	/**
	 * Is the robot currently weakened? Water always weakens it; lava and other mods' fluids only when the matching
	 * config option ({@code lavaCanNerf} / {@code otherLiquidsCanNerf}) is enabled.
	 */
	private boolean isNerfingLiquid() {
		if (this.isInWater()) {
			return true;
		}

		ModConfig config = ModConfig.get();

		if (this.isInLava()) {
			return config.lavaCanNerf;
		}

		return config.otherLiquidsCanNerf && this.isInOtherFluid();
	}

	/** True when the bounding box overlaps a fluid that is neither water nor lava (e.g. a modded one). */
	private boolean isInOtherFluid() {
		AABB box = this.getBoundingBox().deflate(0.05D);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
			for (int y = Mth.floor(box.minY); y <= Mth.floor(box.maxY); y++) {
				for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
					FluidState fluid = this.level().getFluidState(cursor.set(x, y, z));

					if (!fluid.isEmpty() && !fluid.is(FluidTags.WATER) && !fluid.is(FluidTags.LAVA)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** 25 armour / 10 melee while dry, 5 armour / 2 melee in a weakening liquid. */
	private void updateLiquidAttributes() {
		boolean nerfed = this.isNerfingLiquid();
		AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
		AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);

		if (armor != null) {
			armor.setBaseValue(nerfed ? ARMOR_IN_WATER : ARMOR_ON_LAND);
		}

		if (attack != null) {
			attack.setBaseValue(nerfed ? ATTACK_IN_WATER : ATTACK_ON_LAND);
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	/** A machine: it never despawns. */
	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.IRON_GOLEM_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 1.0F);
	}
}
