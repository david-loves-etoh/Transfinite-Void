package io.transfinite_void.mixin;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets the mod widen vanilla attribute caps (armour is clamped to 30 by default, so the greenraystans set would
 * otherwise read as 30 armour). The generated setter is added to {@link RangedAttribute} itself, which is why the final
 * field can be written; {@link Mutable} is required because {@code maxValue} is final.
 */
@Mixin(RangedAttribute.class)
public interface RangedAttributeAccessor {
	@Mutable
	@Accessor("maxValue")
	void transfiniteVoid$setMaxValue(double value);
}
