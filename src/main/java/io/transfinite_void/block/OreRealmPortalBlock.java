package io.transfinite_void.block;

import io.transfinite_void.registry.ModBlocks;
import io.transfinite_void.util.OreRealmPortal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * 矿域传送门方块 — standing inside it teleports the player between the overworld and 矿域 (with a cooldown, so a
 * player cannot bounce back and forth forever).
 * <p>
 * Breaking one block collapses the whole portal: every connected portal block is removed, like the vanilla nether
 * portal, so a single dug block never leaves a floating sheet behind.
 */
public class OreRealmPortalBlock extends Block {
	/** Safety cap for the collapse flood fill. */
	private static final int MAX_COLLAPSE = 256;

	public OreRealmPortalBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (level.isClientSide() || !(entity instanceof ServerPlayer player) || player.getPortalCooldown() > 0) {
			return;
		}

		player.setPortalCooldown(OreRealmPortal.COOLDOWN);
		OreRealmPortal.teleport(player, level, pos);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		BlockState result = super.playerWillDestroy(level, pos, state, player);

		if (!level.isClientSide()) {
			collapse(level, pos);
		}

		return result;
	}

	/** Removes every portal block reachable from {@code origin} through portal blocks. */
	private static void collapse(Level level, BlockPos origin) {
		Set<BlockPos> visited = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		queue.add(origin);
		visited.add(origin);

		while (!queue.isEmpty() && visited.size() <= MAX_COLLAPSE) {
			BlockPos current = queue.poll();

			for (Direction direction : Direction.values()) {
				BlockPos next = current.relative(direction);

				if (!visited.add(next)) {
					continue;
				}

				if (level.getBlockState(next).is(ModBlocks.ORE_REALM_PORTAL)) {
					level.removeBlock(next, false);
					queue.add(next);
				}
			}
		}
	}
}
