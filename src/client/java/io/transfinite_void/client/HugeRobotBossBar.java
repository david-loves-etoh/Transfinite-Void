package io.transfinite_void.client;

import io.transfinite_void.entity.HugeRobotEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

/**
 * 机械巨人 boss bar in {@code #64EEFE}.
 * <p>
 * Vanilla {@code BossEvent.BossBarColor} is a fixed palette (pink / blue / red / green / yellow / purple / white), so an
 * arbitrary hex colour has to be drawn by hand; {@code BossHealthOverlayMixin} cancels the vanilla bar for this boss and
 * calls {@link #draw}. The bar is identified by its title key, which {@link HugeRobotEntity} always uses.
 */
public final class HugeRobotBossBar {
	/** 机械巨人的血条颜色 #64EEFE. */
	public static final int COLOUR = 0xFF64EEFE;
	private static final int BACKGROUND = 0xC0101010;
	private static final int FRAME = 0xFF000000;
	/** Vanilla boss bar geometry. */
	private static final int WIDTH = 182;
	private static final int HEIGHT = 5;

	private HugeRobotBossBar() {
	}

	public static boolean matches(BossEvent bar) {
		return bar.getName().getContents() instanceof TranslatableContents contents
				&& HugeRobotEntity.BOSS_BAR_KEY.equals(contents.getKey());
	}

	public static void draw(GuiGraphics graphics, int x, int y, BossEvent bar, Font font) {
		int filled = (int) (WIDTH * Mth.clamp(bar.getProgress(), 0.0F, 1.0F));

		graphics.fill(x - 1, y - 1, x + WIDTH + 1, y + HEIGHT + 1, FRAME);
		graphics.fill(x, y, x + WIDTH, y + HEIGHT, BACKGROUND);

		if (filled > 0) {
			graphics.fill(x, y, x + filled, y + HEIGHT, COLOUR);
		}

		graphics.drawCenteredString(font, bar.getName(), x + WIDTH / 2, y - 9, 0xFFFFFFFF);
	}
}
