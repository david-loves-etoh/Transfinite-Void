package io.transfinite_void.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Soft-dependency flags. This class must never reference a class of an optional mod, so it is always safe to load; the
 * integration code itself lives in {@link ImmersivePortalsCompat} and is only touched when the flag is set.
 */
public final class Compat {
	public static final boolean IMMERSIVE_PORTALS = FabricLoader.getInstance().isModLoaded("immersive_portals");

	private Compat() {
	}
}
