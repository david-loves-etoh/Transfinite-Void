package io.transfinite_void.item;

import io.transfinite_void.registry.ModBlocks;
import io.transfinite_void.registry.ModEffects;
import io.transfinite_void.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 万神殿 / Pantheon — right-click one of the "altar" blocks to summon its master.
 * <p>
 * Only the three vanilla bosses get 飞升 / Ascension; every other altar (机械巨人, 水晶骑士) summons its master unbuffed.
 * <ul>
 *     <li>iron block → iron golem, 飞升 X for 10:00</li>
 *     <li>wither skeleton skull → wither, 飞升 V for 10:00</li>
 *     <li>dragon head → ender dragon, 飞升 VI for 6:06</li>
 *     <li>钛块 titanium block → 机械巨人 Huge Robot, no 飞升</li>
 *     <li>蓝曜块 cyanisidian block → 水晶战马 Crystal Horse with its 水晶骑士 rider, no 飞升</li>
 * </ul>
 */
public class PantheonItem extends Item {
	public static final int GOLEM_DURATION = 12000;   // 10:00
	public static final int WITHER_DURATION = 12000;  // 10:00
	public static final int DRAGON_DURATION = 7320;   // 6:06

	/** Flip to {@code true} to make the Pantheon a single-use summoning item. */
	public static final boolean CONSUME_ON_USE = false;

	public PantheonItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		Summoning summoning = Summoning.of(state);

		if (summoning == null) {
			return InteractionResult.PASS;
		}

		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}

		Mob mob = summoning.action().summon(serverLevel, pos, state);

		if (mob == null) {
			return InteractionResult.FAIL;
		}

		mob.setPersistenceRequired();

		if (summoning.hasAscension()) {
			mob.addEffect(new MobEffectInstance(
					ModEffects.ASCENSION, summoning.duration(), summoning.amplifier(), false, false, true));
		}

		if (CONSUME_ON_USE && context.getPlayer() != null) {
			context.getItemInHand().shrink(1);
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.transfinite_void.pantheon").withStyle(ChatFormatting.GRAY));
		super.appendHoverText(stack, context, tooltip, flag);
	}

	/** What an altar summons. */
	@FunctionalInterface
	private interface SummonAction {
		Mob summon(ServerLevel level, BlockPos pos, BlockState state);
	}

	private record Summoning(SummonAction action, int amplifier, int duration) {
		/** amplifier value that means "summon without 飞升". */
		private static final int NO_ASCENSION = -1;

		/** A vanilla boss altar: summoned with 飞升. */
		private static Summoning buffed(EntityType<? extends Mob> type, int amplifier, int duration, int yOffset) {
			return new Summoning((level, pos, state) ->
					type.spawn(level, spawnPos(pos, state, yOffset), MobSpawnType.COMMAND), amplifier, duration);
		}

		/** Any other altar: summoned as-is, no 飞升. */
		private static Summoning plain(EntityType<? extends Mob> type, int yOffset) {
			return new Summoning((level, pos, state) ->
					type.spawn(level, spawnPos(pos, state, yOffset), MobSpawnType.COMMAND), NO_ASCENSION, 0);
		}

		private boolean hasAscension() {
			return this.amplifier != NO_ASCENSION;
		}

		private static Summoning of(BlockState state) {
			if (state.is(Blocks.IRON_BLOCK)) {
				return buffed(EntityType.IRON_GOLEM, 9, GOLEM_DURATION, 1);
			}

			if (state.is(ModBlocks.TITANIUM_BLOCK)) {
				return plain(ModEntities.HUGE_ROBOT, 1);
			}

			// the crystal horse mounts its own knight, so summoning the horse is enough
			if (state.is(ModBlocks.CYANISIDIAN_BLOCK)) {
				return plain(ModEntities.CRYSTAL_HORSE, 1);
			}

			if (state.is(Blocks.WITHER_SKELETON_SKULL) || state.is(Blocks.WITHER_SKELETON_WALL_SKULL)) {
				return buffed(EntityType.WITHER, 4, WITHER_DURATION, 1);
			}

			if (state.is(Blocks.DRAGON_HEAD) || state.is(Blocks.DRAGON_WALL_HEAD)) {
				// the ender dragon is 6 blocks tall, so it needs more head-room above the altar
				return buffed(EntityType.ENDER_DRAGON, 5, DRAGON_DURATION, 3);
			}

			return null;
		}

		/**
		 * Floor-mounted altars summon on top of themselves; wall-mounted skulls/heads (which carry a facing property)
		 * summon in front of the wall so the mob is not stuck inside blocks.
		 */
		private static BlockPos spawnPos(BlockPos pos, BlockState state, int yOffset) {
			if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
				Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);

				if (facing.getAxis().isHorizontal()) {
					return pos.relative(facing);
				}
			}

			return pos.above(yOffset);
		}
	}
}
