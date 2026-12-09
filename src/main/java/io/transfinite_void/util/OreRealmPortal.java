package io.transfinite_void.util;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.compat.Compat;
import io.transfinite_void.compat.ImmersivePortalsCompat;
import io.transfinite_void.registry.ModBlocks;
import io.transfinite_void.registry.ModTags;
import io.transfinite_void.worldgen.OreRealmChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * 圆石传送门 / cobblestone portal — frame detection, activation and the actual teleport into 矿域.
 * <p>
 * A frame is built out of {@code #transfinite_void:ore_realm_portal_frame} (cobblestone) around a rectangular hole of
 * at least 2x3. Right-clicking the frame with flint and steel fills the hole with portal blocks and detonates a crater
 * at the matching coordinates in 矿域, so the player does not arrive inside solid cobblestone.
 */
public final class OreRealmPortal {
	public static final ResourceKey<Level> ORE_REALM_KEY =
			ResourceKey.create(Registries.DIMENSION, TransfiniteVoid.id("ore_realm"));

	/** 10 seconds, so arriving inside the return portal does not bounce the player straight back. */
	public static final int COOLDOWN = 200;
	public static final float ACTIVATION_EXPLOSION_RADIUS = 5.0F;
	/** Largest interior the frame scanner accepts, per side. */
	private static final int MAX_SIZE = 21;
	private static final int MIN_WIDTH = 2;
	private static final int MIN_HEIGHT = 3;
	/** Safety cap for the collapse flood fill. */
	private static final int MAX_COLLAPSE = 256;

	private OreRealmPortal() {
	}

	/** @return {@code true} when a portal was created (and the destination prepared). */
	public static boolean tryActivate(ServerLevel level, BlockPos clicked, ServerPlayer player) {
		if (!level.getBlockState(clicked).is(ModTags.ORE_REALM_PORTAL_FRAME)) {
			return false;
		}

		// Several neighbours can be open air (e.g. the flattened area around a freshly built frame, or any carved
		// hole in 矿域 where cobblestone is both wall and frame). The actual frame opening is the *smallest* valid
		// rectangle, so pick that instead of the first match.
		PortalRect best = null;

		for (Direction direction : Direction.values()) {
			PortalRect rect = findPortal(level, clicked.relative(direction));

			if (rect != null && (best == null || rect.area() < best.area())) {
				best = rect;
			}
		}

		return best != null && activate(level, best);
	}

	/**
	 * Lights a validated frame, in either direction (overworld → 矿域 and 矿域 → overworld). With Immersive Portals
	 * installed the portal is an IP portal entity, which gives the real see-through view (IP only renders its own
	 * portals); otherwise the interior is filled with portal blocks.
	 */
	private static boolean activate(ServerLevel level, PortalRect rect) {
		MinecraftServer server = level.getServer();

		if (server == null) {
			return false;
		}

		ServerLevel other = counterpart(server, level);

		if (other == null) {
			return false;
		}

		BlockPos source = rect.interiorBottomLeft;
		// same X/Z, Y clamped into the other dimension's build range; never the same dimension we build in
		BlockPos target = destination(other, source.getX(), source.getY(), source.getZ());
		other.getChunk(target);

		if (Compat.IMMERSIVE_PORTALS) {
			// clear the arrival side of the *other* dimension, so the return portal is not created inside stone
			other.explode(null, target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D,
					ACTIVATION_EXPLOSION_RADIUS, Level.ExplosionInteraction.BLOCK);
			openPocket(other, target);

			Vec3 axisW = Vec3.atLowerCornerOf(rect.right.getNormal());
			Vec3 axisH = new Vec3(0.0D, 1.0D, 0.0D);
			Vec3 centre = Vec3.atLowerCornerOf(source)
					.add(axisW.scale(rect.width / 2.0D))
					.add(axisH.scale(rect.height / 2.0D));
			Vec3 returnCentre = new Vec3(target.getX() + 0.5D, target.getY() + rect.height / 2.0D,
					target.getZ() + 0.5D);

			if (ImmersivePortalsCompat.createPortalPair(level, centre, axisW, axisH, rect.width, rect.height,
					other, returnCentre)) {
				return true;
			}
		}

		if (!fill(level, rect)) {
			return false;
		}

		prepareDestination(server, level, source);
		return true;
	}

	/** The dimension a portal built in {@code level} leads to: 矿域 from anywhere else, the overworld from 矿域. */
	private static ServerLevel counterpart(MinecraftServer server, ServerLevel level) {
		return server.getLevel(ORE_REALM_KEY.equals(level.dimension()) ? Level.OVERWORLD : ORE_REALM_KEY);
	}

	/**
	 * Called when a frame block is broken: a portal without a complete frame has to disappear, so the whole sheet is
	 * collapsed instead of floating in the air. Immersive Portals portals standing in the frame are removed as well.
	 */
	public static void onFrameBroken(ServerLevel level, BlockPos framePos) {
		for (BlockPos candidate : BlockPos.betweenClosed(framePos.offset(-1, -1, -1), framePos.offset(1, 1, 1))) {
			if (level.getBlockState(candidate).is(ModBlocks.ORE_REALM_PORTAL)) {
				collapse(level, candidate.immutable());
				break;
			}
		}

		if (Compat.IMMERSIVE_PORTALS) {
			Vec3 centre = Vec3.atCenterOf(framePos);
			ImmersivePortalsCompat.removePortalsNear(level, centre, 8.0D);

			MinecraftServer server = level.getServer();
			boolean inRealm = ORE_REALM_KEY.equals(level.dimension());
			ServerLevel other = server == null ? null : server.getLevel(inRealm ? Level.OVERWORLD : ORE_REALM_KEY);

			if (other != null) {
				// the other side sits at the matching X/Z, up to half a frame away from the broken block
				ImmersivePortalsCompat.removePortalsNear(other, new Vec3(centre.x, centre.y, centre.z), 14.0D);
			}
		}
	}

	/** Removes every portal block reachable from {@code origin} through portal blocks, including the origin itself. */
	public static void collapse(Level level, BlockPos origin) {
		Set<BlockPos> visited = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		visited.add(origin);
		queue.add(origin);

		if (level.getBlockState(origin).is(ModBlocks.ORE_REALM_PORTAL)) {
			level.removeBlock(origin, false);
		}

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

	/** Swaps the interior of a validated frame for portal blocks. */
	private static boolean fill(ServerLevel level, PortalRect rect) {
		for (int w = 0; w < rect.width; w++) {
			for (int h = 0; h < rect.height; h++) {
				BlockPos pos = rect.interiorBottomLeft.relative(rect.right, w).above(h);
				level.setBlockAndUpdate(pos, ModBlocks.ORE_REALM_PORTAL.defaultBlockState());
			}
		}

		return true;
	}

	/**
	 * Detonates a crater at the matching coordinates in the other dimension (same X/Z, source Y) and builds a complete
	 * cobblestone portal next to it, so the player can always come back.
	 */
	private static void prepareDestination(MinecraftServer server, ServerLevel sourceLevel, BlockPos source) {
		ServerLevel other = counterpart(server, sourceLevel);

		if (other == null) {
			return;
		}

		BlockPos target = destination(other, source.getX(), source.getY(), source.getZ());
		other.getChunk(target);
		other.explode(null, target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D,
				ACTIVATION_EXPLOSION_RADIUS, Level.ExplosionInteraction.BLOCK);

		buildPortal(other, target.offset(3, 0, 0));
	}

	/** A real 2x3 portal: cobblestone ring, portal blocks inside, clear air around it. */
	private static void buildPortal(ServerLevel level, BlockPos interior) {
		BlockState frame = Blocks.COBBLESTONE.defaultBlockState();
		BlockState portal = ModBlocks.ORE_REALM_PORTAL.defaultBlockState();

		for (int dx = -2; dx <= 3; dx++) {
			for (int dy = -2; dy <= 4; dy++) {
				for (int dz = -2; dz <= 2; dz++) {
					level.setBlockAndUpdate(interior.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
				}
			}
		}

		for (int w = -1; w <= MIN_WIDTH; w++) {
			level.setBlockAndUpdate(interior.offset(w, -1, 0), frame);
			level.setBlockAndUpdate(interior.offset(w, MIN_HEIGHT, 0), frame);
		}

		for (int h = 0; h < MIN_HEIGHT; h++) {
			level.setBlockAndUpdate(interior.offset(-1, h, 0), frame);
			level.setBlockAndUpdate(interior.offset(MIN_WIDTH, h, 0), frame);
		}

		for (int w = 0; w < MIN_WIDTH; w++) {
			for (int h = 0; h < MIN_HEIGHT; h++) {
				level.setBlockAndUpdate(interior.offset(w, h, 0), portal);
			}
		}
	}

	/** Teleports the player in or out of 矿域, opening a small pocket first so arrival is never suffocating. */
	public static void teleport(ServerPlayer player, Level source, BlockPos portalPos) {
		MinecraftServer server = player.getServer();

		if (server == null) {
			return;
		}

		boolean leavingRealm = source.dimension().equals(ORE_REALM_KEY);
		ServerLevel target = server.getLevel(leavingRealm ? Level.OVERWORLD : ORE_REALM_KEY);

		if (target == null) {
			return;
		}

		BlockPos destination = destination(target, portalPos.getX(), portalPos.getY(), portalPos.getZ());
		target.getChunk(destination);
		openPocket(target, destination);

		player.teleportTo(target, destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D,
				player.getYRot(), player.getXRot());
		player.setPortalCooldown(COOLDOWN);
	}

	/** Same X/Z, Y clamped into the target's build range. */
	private static BlockPos destination(Level level, int x, int y, int z) {
		int minY = level.getMinBuildHeight() + 4;
		int maxY = level.getMaxBuildHeight() - 8;

		return new BlockPos(x, Math.max(minY, Math.min(maxY, y)), z);
	}

	/** Clears a 3x3x3 pocket when the arrival spot is not free-standing air. */
	private static void openPocket(ServerLevel level, BlockPos centre) {
		if (level.getBlockState(centre).isAir() && level.getBlockState(centre.above()).isAir()) {
			return;
		}

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = 0; dy <= 2; dy++) {
					BlockPos pos = centre.offset(dx, dy, dz);
					level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
				}
			}
		}
	}

	private static PortalRect findPortal(Level level, BlockPos origin) {
		if (!isInterior(level, origin)) {
			return null;
		}

		PortalRect xAxis = scan(level, origin, Direction.Axis.X);

		if (xAxis != null) {
			return xAxis;
		}

		return scan(level, origin, Direction.Axis.Z);
	}

	private static PortalRect scan(Level level, BlockPos origin, Direction.Axis axis) {
		Direction left = axis == Direction.Axis.X ? Direction.WEST : Direction.NORTH;
		Direction right = left.getOpposite();

		int leftWidth = 0;

		while (leftWidth < MAX_SIZE && isInterior(level, origin.relative(left, leftWidth + 1))) {
			leftWidth++;
		}

		int rightWidth = 0;

		while (rightWidth < MAX_SIZE && isInterior(level, origin.relative(right, rightWidth + 1))) {
			rightWidth++;
		}

		int down = 0;

		while (down < MAX_SIZE && isInterior(level, origin.relative(Direction.DOWN, down + 1))) {
			down++;
		}

		int up = 0;

		while (up < MAX_SIZE && isInterior(level, origin.relative(Direction.UP, up + 1))) {
			up++;
		}

		int width = leftWidth + rightWidth + 1;
		int height = down + up + 1;

		if (width < MIN_WIDTH || height < MIN_HEIGHT) {
			return null;
		}

		BlockPos bottomLeft = origin.relative(left, leftWidth).relative(Direction.DOWN, down);

		// the whole rectangle must be open
		for (int w = 0; w < width; w++) {
			for (int h = 0; h < height; h++) {
				if (!isInterior(level, bottomLeft.relative(right, w).above(h))) {
					return null;
				}
			}
		}

		// and it must be ringed by frame blocks
		for (int w = 0; w < width; w++) {
			if (!isFrame(level, bottomLeft.relative(right, w).below())) {
				return null;
			}

			if (!isFrame(level, bottomLeft.relative(right, w).above(height))) {
				return null;
			}
		}

		for (int h = 0; h < height; h++) {
			if (!isFrame(level, bottomLeft.relative(left).above(h))) {
				return null;
			}

			if (!isFrame(level, bottomLeft.relative(right, width).above(h))) {
				return null;
			}
		}

		return new PortalRect(bottomLeft, right, width, height);
	}

	private static boolean isInterior(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);

		if (state.is(ModBlocks.ORE_REALM_PORTAL)) {
			return true;
		}

		if (!state.isAir()) {
			return false;
		}

		FluidState fluid = state.getFluidState();

		return fluid.isEmpty();
	}

	private static boolean isFrame(Level level, BlockPos pos) {
		return level.getBlockState(pos).is(ModTags.ORE_REALM_PORTAL_FRAME);
	}

	private record PortalRect(BlockPos interiorBottomLeft, Direction right, int width, int height) {
		private int area() {
			return this.width * this.height;
		}
	}
}
