package io.transfinite_void.entity;

import io.transfinite_void.util.BossBar;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 水晶骑士 / Crystal Knight — a tall crystal-armoured knight riding {@link CrystalHorseEntity}.
 * <p>
 * 6666 health, 32 armour, 15 melee. While its 战马 is alive it can use 马跳: a leap that hits every entity in a 5x5 area
 * for the damage of a mace strike after a 3-block fall.
 */
public class CrystalKnightEntity extends Monster {
	public static final String BOSS_BAR_KEY = "entity.transfinite_void.crystal_knight";

	public static final float MAX_HEALTH = 6666.0F;
	public static final double ARMOR = 32.0D;
	public static final double ATTACK_DAMAGE = 15.0D;

	/** 马跳 reaches a 5x5 area centred on the knight. */
	public static final double HORSE_JUMP_RADIUS = 2.5D;
	/** Fall height that the 马跳 damage is based on (3 blocks). */
	public static final float HORSE_JUMP_FALL_HEIGHT = 3.0F;
	public static final int HORSE_JUMP_COOLDOWN = 200;
	/** 重锤 / mace base attack damage. */
	public static final float MACE_BASE_DAMAGE = 6.0F;
	/** 马跳 damage: a mace smash after a 3-block fall = 6 + 4 x 3 = 18. */
	public static final float HORSE_JUMP_DAMAGE = MACE_BASE_DAMAGE + maceSmashBonus(HORSE_JUMP_FALL_HEIGHT);

	private final BossBar bossBar = new BossBar(BOSS_BAR_KEY);
	private int horseJumpCooldown;

	public CrystalKnightEntity(EntityType<? extends CrystalKnightEntity> type, Level level) {
		super(type, level);
		this.xpReward = 800;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH)
				.add(Attributes.ARMOR, ARMOR)
				.add(Attributes.ARMOR_TOUGHNESS, 12.0D)
				.add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, 0.25D)
				.add(Attributes.FOLLOW_RANGE, 48.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
	}

	/** Vanilla mace smash bonus for a given fall distance (1.21.1 {@code MaceItem#getAttackDamageBonus}). */
	private static float maceSmashBonus(float fallDistance) {
		if (fallDistance <= 3.0F) {
			return 4.0F * fallDistance;
		}

		if (fallDistance <= 8.0F) {
			return 12.0F + 2.0F * (fallDistance - 3.0F);
		}

		return 22.0F + (fallDistance - 8.0F);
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
			this.bossBar.tick(this);
			this.tickHorseJump();
		}
	}

	/** 马跳 — only possible while the 战马 is alive. */
	private void tickHorseJump() {
		if (this.horseJumpCooldown > 0) {
			this.horseJumpCooldown--;
			return;
		}

		CrystalHorseEntity horse = this.getHorse();

		if (horse == null || !horse.isAlive() || !horse.onGround()) {
			return;
		}

		List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, this.horseJumpArea(),
				this::canHorseJumpHit);

		if (targets.isEmpty()) {
			return;
		}

		horse.performJump();

		DamageSource source = this.damageSources().mobAttack(this);

		for (LivingEntity target : targets) {
			target.hurt(source, HORSE_JUMP_DAMAGE);
		}

		this.horseJumpCooldown = HORSE_JUMP_COOLDOWN;
	}

	private AABB horseJumpArea() {
		Entity centre = this.getVehicle() != null ? this.getVehicle() : this;

		return new AABB(
				centre.getX() - HORSE_JUMP_RADIUS, centre.getY() - 1.0D, centre.getZ() - HORSE_JUMP_RADIUS,
				centre.getX() + HORSE_JUMP_RADIUS, centre.getY() + 4.0D, centre.getZ() + HORSE_JUMP_RADIUS);
	}

	private boolean canHorseJumpHit(LivingEntity entity) {
		if (entity == this || entity == this.getVehicle() || !entity.isAlive()) {
			return false;
		}

		return !(entity instanceof CrystalKnightEntity) && !(entity instanceof CrystalHorseEntity);
	}

	/** The 战马 this knight rides, or the nearest living one if it was knocked off. */
	public CrystalHorseEntity getHorse() {
		if (this.getVehicle() instanceof CrystalHorseEntity horse) {
			return horse;
		}

		List<CrystalHorseEntity> horses = this.level().getEntitiesOfClass(CrystalHorseEntity.class,
				this.getBoundingBox().inflate(8.0D), LivingEntity::isAlive);

		return horses.isEmpty() ? null : horses.get(0);
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossBar.onStartSeenByPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossBar.onStopSeenByPlayer(player);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.AMETHYST_BLOCK_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.AMETHYST_BLOCK_BREAK;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.AMETHYST_BLOCK_STEP, 0.8F, 1.0F);
	}
}
