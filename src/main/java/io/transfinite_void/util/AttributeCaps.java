package io.transfinite_void.util;

import io.transfinite_void.mixin.RangedAttributeAccessor;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * Vanilla clamps its ranged attributes, and armour stops at 30 points — a single greenraystans chestplate already
 * declares 88, so without widening the cap every piece of late-game gear, the HUD armour bar and the attribute value
 * would all read 30.
 */
public final class AttributeCaps {
	private static final double WIDE = 1024.0D;
	/** 水晶骑士 alone has 6666 health, so the vanilla 1024 cap has to be raised far above that. */
	private static final double HEALTH_WIDE = 100000.0D;

	private AttributeCaps() {
	}

	/** Must run on both the server and the client (the client reads the synced attribute values too). */
	public static void widen() {
		setMax(Attributes.ARMOR, WIDE);
		setMax(Attributes.ARMOR_TOUGHNESS, WIDE);
		setMax(Attributes.MAX_HEALTH, HEALTH_WIDE);
	}

	private static void setMax(Holder<Attribute> attribute, double max) {
		if (attribute.value() instanceof RangedAttribute ranged && ranged instanceof RangedAttributeAccessor accessor
				&& ranged.getMaxValue() < max) {
			accessor.transfiniteVoid$setMaxValue(max);
		}
	}
}
