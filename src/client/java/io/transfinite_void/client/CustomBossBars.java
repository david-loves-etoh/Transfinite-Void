package io.transfinite_void.client;

import io.transfinite_void.entity.CrystalHorseEntity;
import io.transfinite_void.entity.CrystalKnightEntity;
import io.transfinite_void.entity.HugeRobotEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

import java.util.Map;

/**
 * Mod boss bars in their exact colours.
 * <p>
 * Vanilla {@code BossEvent.BossBarColor} is a fixed palette (pink / blue / red / green / yellow / purple / white), so an
 * arbitrary hex colour has to be drawn by hand: {@code BossHealthOverlayMixin} cancels the vanilla bar for these bosses
 * and calls {@link #draw}. A bar is identified by its title key, which the boss entities always use.
 */
public final class CustomBossBars {
	private static final Map<String, Integer> COLOURS = Map.of(
			HugeRobotEntity.BOSS_BAR_KEY, 0xFF64EEFE,      // 机械巨人 #64EEFE
			CrystalKnightEntity.BOSS_BAR_KEY, 0xFFFE3299,  // 水晶骑士 #FE3299
			CrystalHorseEntity.BOSS_BAR_KEY, 0xFFEE2166);  // 水晶战马 #EE2166

	private static final int BACKGROUND = 0xC0101010;
	private static final int FRAME = 0xFF000000;
	/** Vanilla boss bar geometry. */
	private static final int WIDTH = 182;
	private static final int HEIGHT = 5;

	private CustomBossBars() {
	}

	private static Integer colourOf(BossEvent bar) {
		if (!(bar.getName().getContents() instanceof TranslatableContents contents)) {
			return null;
		}

		return COLOURS.get(contents.getKey());
	}

	public static boolean matches(BossEvent bar) {
		return colourOf(bar) != null;
	}

	public static void draw(GuiGraphics graphics, int x, int y, BossEvent bar, Font font) {
		Integer colour = colourOf(bar);

		if (colour == null) {
			return;
		}

		int filled = (int) (WIDTH * Mth.clamp(bar.getProgress(), 0.0F, 1.0F));

		graphics.fill(x - 1, y - 1, x + WIDTH + 1, y + HEIGHT + 1, FRAME);
		graphics.fill(x, y, x + WIDTH, y + HEIGHT, BACKGROUND);

		if (filled > 0) {
			graphics.fill(x, y, x + filled, y + HEIGHT, colour);
		}

		graphics.drawCenteredString(font, bar.getName(), x + WIDTH / 2, y - 9, 0xFFFFFFFF);
	}
}
