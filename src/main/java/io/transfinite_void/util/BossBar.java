package io.transfinite_void.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

/**
 * Boss bar plumbing for mod bosses: one {@link ServerBossEvent} per entity, progress refreshed from the caller.
 * <p>
 * The bar colour on the wire is always {@link BossEvent.BossBarColor#BLUE}, because vanilla's palette cannot express the
 * real colours; the client matches the bar by its translation key and paints it itself (see
 * {@code io.transfinite_void.client.CustomBossBars}).
 */
public final class BossBar {
	private final ServerBossEvent event;

	public BossBar(String translationKey) {
		this.event = new ServerBossEvent(Component.translatable(translationKey),
				BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
	}

	public void tick(LivingEntity owner) {
		this.event.setProgress(Math.min(1.0F, owner.getHealth() / Math.max(1.0F, owner.getMaxHealth())));
	}

	public void onStartSeenByPlayer(ServerPlayer player) {
		this.event.addPlayer(player);
	}

	public void onStopSeenByPlayer(ServerPlayer player) {
		this.event.removePlayer(player);
	}
}
