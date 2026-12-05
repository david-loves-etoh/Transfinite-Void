package io.transfinite_void.entity;

import io.transfinite_void.registry.ModEntities;
import io.transfinite_void.util.BossBar;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 水晶战马 / Crystal Horse — the mount of {@link CrystalKnightEntity}, shaped like a horse / skeleton horse.
 * <p>
 * 1618 health, 10 armour, 15 melee. A horse always brings its knight: when one is spawned without a rider (spawn egg,
 * {@code /summon}, 万神殿) the knight is created and mounted on its first tick.
 */
public class CrystalHorseEntity extends Horse {
	public static final String BOSS_BAR_KEY = "entity.transfinite_void.crystal_horse";

	public static final float MAX_HEALTH = 1618.0F;
	public static final double ARMOR = 10.0D;
	public static final double ATTACK_DAMAGE = 15.0D;

	private final BossBar bossBar = new BossBar(BOSS_BAR_KEY);
	private boolean packChecked;
	private int ticksSinceSpawn;

	public CrystalHorseEntity(EntityType<? extends CrystalHorseEntity> type, Level level) {
		super(type, level);
		this.xpReward = 300;
		this.setTamed(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Horse.createBaseHorseAttributes()
				.add(Attributes.MAX_HEALTH, MAX_HEALTH)
				.add(Attributes.ARMOR, ARMOR)
				.add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, 0.32D)
				.add(Attributes.JUMP_STRENGTH, 0.9D)
				.add(Attributes.FOLLOW_RANGE, 40.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.2D, true));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level().isClientSide()) {
			this.bossBar.tick(this);

			// the knight is mounted once the horse itself is in the level; a horse loaded from disk already has its
			// saved rider, so nothing is duplicated
			if (!this.packChecked && ++this.ticksSinceSpawn >= 2) {
				this.packChecked = true;

				if (this.getFirstPassenger() == null) {
					this.mountKnight();
				}
			}
		}
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
			SpawnGroupData spawnData) {
		this.setTamed(true);
		return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
	}

	/** Spawns a {@link CrystalKnightEntity} and puts it on this horse. */
	public CrystalKnightEntity mountKnight() {
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return null;
		}

		CrystalKnightEntity knight = ModEntities.CRYSTAL_KNIGHT.create(serverLevel);

		if (knight == null) {
			return null;
		}

		knight.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
		knight.setPersistenceRequired();
		serverLevel.addFreshEntity(knight);
		knight.startRiding(this, true);

		return knight;
	}

	/** 马跳 leap — the knight triggers this right before its area attack. */
	public void performJump() {
		Vec3 look = this.getLookAngle().scale(0.35D);
		this.setDeltaMovement(look.x, 0.75D, look.z);
		this.hasImpulse = true;
		this.playSound(SoundEvents.HORSE_JUMP, 1.0F, 1.0F);
	}

	/** A boss pack, not a breeding animal. */
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return null;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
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
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SKELETON_HORSE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SKELETON_HORSE_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SKELETON_HORSE_HURT, 0.6F, 1.0F);
	}
}
