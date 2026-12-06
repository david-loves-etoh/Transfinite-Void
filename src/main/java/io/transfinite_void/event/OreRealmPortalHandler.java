package io.transfinite_void.event;

import io.transfinite_void.registry.ModTags;
import io.transfinite_void.util.OreRealmPortal;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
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
 * 圆石传送门: using flint and steel on a cobblestone block that belongs to a valid frame fills the frame with portal
 * blocks and detonates the arrival crater in 矿域. Breaking a frame block collapses the portal again, so a frame that
 * lost a cobblestone never leaves a floating sheet of portal blocks behind.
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

		// breaking any cobblestone of the frame kills the portal it belongs to
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel serverLevel) || !state.is(ModTags.ORE_REALM_PORTAL_FRAME)) {
				return;
			}

			OreRealmPortal.onFrameBroken(serverLevel, pos);
		});
	}
}
