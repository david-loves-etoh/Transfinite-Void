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
 * <p>
 * The bar packet only carries a 0..1 progress, so the current max health is carried as an (unused, and therefore
 * invisible) translation argument of the title: {@code CustomBossBars} reads it back to print exact
 * {@code current/max} numbers, which matters because 存在抹除 permanently lowers a boss' max health.
 */
public final class BossBar {
	private final String translationKey;
	private final ServerBossEvent event;
	private int lastMaxHealth = -1;

	public BossBar(String translationKey) {
		this.translationKey = translationKey;
		this.event = new ServerBossEvent(Component.translatable(translationKey),
				BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
	}

	public void tick(LivingEntity owner) {
		float maxHealth = Math.max(1.0F, owner.getMaxHealth());
		this.event.setProgress(Math.min(1.0F, owner.getHealth() / maxHealth));

		int rounded = Math.round(maxHealth);

		if (rounded != this.lastMaxHealth) {
			this.lastMaxHealth = rounded;
			this.event.setName(Component.translatable(this.translationKey, rounded));
		}
	}

	public void onStartSeenByPlayer(ServerPlayer player) {
		this.event.addPlayer(player);
	}

	public void onStopSeenByPlayer(ServerPlayer player) {
		this.event.removePlayer(player);
	}
}
