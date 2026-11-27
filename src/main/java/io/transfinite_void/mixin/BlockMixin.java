package io.transfinite_void.mixin;

import io.transfinite_void.util.AutoSmelt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 绿晶镐的自动烧炼: while {@link AutoSmelt} has a pending flag, every stack the broken block drops is replaced by its
 * furnace result. The flag is consumed before the replacement is spawned so the nested {@code popResource} call is not
 * transformed again.
 */
@Mixin(Block.class)
public abstract class BlockMixin {
	@Inject(method = "popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V",
			at = @At("HEAD"),
			cancellable = true)
	private static void transfiniteVoid$autoSmelt(Level level, BlockPos pos, ItemStack stack, CallbackInfo ci) {
		if (!AutoSmelt.isPending() || stack.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
			return;
		}

		ItemStack smelted = AutoSmelt.smelt(serverLevel, stack);

		if (smelted == stack || smelted.isEmpty()) {
			return;
		}

		AutoSmelt.clear();
		Block.popResource(serverLevel, pos, smelted);
		ci.cancel();
	}
}
