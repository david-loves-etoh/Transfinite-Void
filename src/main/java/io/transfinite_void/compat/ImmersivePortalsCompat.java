package io.transfinite_void.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.api.PortalAPI;
import qouteall.imm_ptl.core.portal.Portal;

/**
 * Immersive Portals integration (compile-only dependency, see {@code build.gradle}).
 * <p>
 * IP renders real portals by rendering the other side through a portal surface, and only knows about its own portal
 * entities. So when IP is installed the 矿域 portal is not made of portal blocks at all: a two-way
 * {@link Portal} pair is spawned, which gives the see-through view for free. Without IP everything falls back to the
 * block portal ({@code OreRealmPortalBlock}).
 * <p>
 * <b>This class must only be loaded when {@link Compat#IMMERSIVE_PORTALS} is true.</b>
 */
public final class ImmersivePortalsCompat {
	private ImmersivePortalsCompat() {
	}

	/**
	 * Creates a visible portal in {@code level} and its return portal in {@code destination}.
	 *
	 * @param centre            centre of the portal surface, in {@code level}
	 * @param axisW             direction of the portal width (unit vector)
	 * @param axisH             direction of the portal height (unit vector)
	 * @param destinationCentre centre of the return portal surface, in {@code destination}
	 * @return {@code false} when IP refused to create the portal, so the caller can fall back
	 */
	public static boolean createPortalPair(ServerLevel level, Vec3 centre, Vec3 axisW, Vec3 axisH, double width,
			double height, ServerLevel destination, Vec3 destinationCentre) {
		Portal forward = spawn(level, centre, axisW, axisH, width, height, destination, destinationCentre);

		if (forward == null) {
			return false;
		}

		// the return portal; its width axis is mirrored so the two sides face each other like IP's own bi-way pairs
		spawn(destination, destinationCentre, axisW.scale(-1.0D), axisH, width, height, level, centre);

		return true;
	}

	/** Creates and spawns one portal; {@code null} when the level rejected it. */
	private static Portal spawn(ServerLevel level, Vec3 centre, Vec3 axisW, Vec3 axisH, double width, double height,
			ServerLevel destination, Vec3 destinationCentre) {
		Portal portal = Portal.ENTITY_TYPE.create(level);

		if (portal == null) {
			return null;
		}

		portal.setOriginPos(centre);
		portal.setAxisW(axisW);
		portal.setAxisH(axisH);
		portal.setWidth(width);
		portal.setHeight(height);
		// no rotation (the two sides line up 1:1), scale 1
		PortalAPI.setPortalTransformation(portal, destination.dimension(), destinationCentre, null, 1.0D);

		boolean added = level.addFreshEntity(portal);

		return added && !portal.isRemoved() ? portal : null;
	}

	/** Removes every Immersive Portals portal whose position is within {@code radius} of {@code centre}. */
	public static void removePortalsNear(ServerLevel level, Vec3 centre, double radius) {
		AABB area = new AABB(centre.x - radius, centre.y - radius, centre.z - radius,
				centre.x + radius, centre.y + radius, centre.z + radius);

		for (Portal portal : level.getEntitiesOfClass(Portal.class, area)) {
			portal.discard();
		}
	}
}
