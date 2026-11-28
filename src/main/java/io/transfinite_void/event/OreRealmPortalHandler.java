package io.transfinite_void.event;

import io.transfinite_void.util.OreRealmPortal;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;

/**
 * Lights 圆石传送门: using flint and steel on a cobblestone block that belongs to a valid frame fills the frame with
 * portal blocks and detonates the arrival crater in 矿域.
 */
public final class OreRealmPortalHandler {
	private OreRealmPortalHandler() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (!(stack.getItem() instanceof FlintAndSteelItem) || !(player instanceof ServerPlayer serverPlayer)
					|| !(level instanceof ServerLevel serverLevel)) {
				return InteractionResult.PASS;
			}

			BlockPos clicked = hit.getBlockPos();

			if (!OreRealmPortal.tryActivate(serverLevel, clicked, serverPlayer)) {
				return InteractionResult.PASS;
			}

			level.playSound(null, clicked, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
			stack.hurtAndBreak(1, serverPlayer, LivingEntity.getSlotForHand(hand));

			return InteractionResult.SUCCESS;
		});
	}
}
