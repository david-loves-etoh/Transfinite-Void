package io.transfinite_void.client.mixin;

import io.transfinite_void.client.HugeRobotBossBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the 机械巨人 boss bar in its own colour ({@code #64EEFE}) instead of one of the seven vanilla
 * {@code BossBarColor}s. Every other boss bar keeps the vanilla rendering.
 */
@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
	@Inject(method = "drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V",
			at = @At("HEAD"),
			cancellable = true)
	private void transfiniteVoid$customBossBarColour(GuiGraphics graphics, int x, int y, BossEvent bar,
			CallbackInfo ci) {
		if (!HugeRobotBossBar.matches(bar)) {
			return;
		}

		HugeRobotBossBar.draw(graphics, x, y, bar, Minecraft.getInstance().font);
		ci.cancel();
	}
}
