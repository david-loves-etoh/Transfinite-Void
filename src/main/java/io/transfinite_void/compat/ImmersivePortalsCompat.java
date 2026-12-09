package io.transfinite_void.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.api.PortalAPI;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.portal.PortalManipulation;

/**
 * Immersive Portals integration (compile-only dependency, see {@code build.gradle}).
 * <p>
 * IP renders real portals by drawing the other side through a portal entity, and only knows about its own portal
 * entities. So when IP is installed the 矿域 portal is not made of portal blocks at all: a portal pair is spawned,
 * which gives the see-through view for free. Without IP everything falls back to the block portal
 * ({@code OreRealmPortalBlock}).
 * <p>
 * A single {@link Portal} is only visible (and only usable for teleporting) from the side its normal points away from,
 * so the pair is completed with IP's own helper: {@code completeBiWayBiFacedPortal} adds a flipped twin next to every
 * portal, which makes both faces look into the other dimension and lets the player enter from either side.
 * <p>
 * <b>This class must only be loaded when {@link Compat#IMMERSIVE_PORTALS} is true.</b>
 */
public final class ImmersivePortalsCompat {
	private ImmersivePortalsCompat() {
	}

	/**
	 * Creates the portal at the frame and the complete return arrangement in {@code destination}.
	 *
	 * @param level             dimension the frame was built in
	 * @param centre            centre of the portal surface, in {@code level}
	 * @param axisW             direction of the portal width (unit vector)
	 * @param axisH             direction of the portal height (unit vector)
	 * @param destination       dimension the frame leads to
	 * @param destinationCentre centre of the return portal surface, in {@code destination}
	 * @return {@code false} when IP refused to create the portal, so the caller can fall back to portal blocks
	 */
	public static boolean createPortalPair(ServerLevel level, Vec3 centre, Vec3 axisW, Vec3 axisH, double width,
			double height, ServerLevel destination, Vec3 destinationCentre) {
		Portal portal = Portal.ENTITY_TYPE.create(level);

		if (portal == null) {
			return false;
		}

		portal.setOriginPos(centre);
		portal.setAxisW(axisW);
		portal.setAxisH(axisH);
		portal.setWidth(width);
		portal.setHeight(height);
		// no rotation (the two sides line up 1:1), scale 1
		PortalAPI.setPortalTransformation(portal, destination.dimension(), destinationCentre, null, 1.0D);

		if (!level.addFreshEntity(portal) || portal.isRemoved()) {
			return false;
		}

		// adds the flipped twin (other face) here plus the reversed pair in the destination dimension, and removes
		// previously created portals that would overlap
		PortalManipulation.completeBiWayBiFacedPortal(portal, removed -> {
		}, added -> {
		}, Portal.ENTITY_TYPE);

		return true;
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
