package io.transfinite_void.client;

import io.transfinite_void.entity.CrystalHorseEntity;
import io.transfinite_void.entity.CrystalKnightEntity;
import io.transfinite_void.entity.HugeRobotEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;

import java.util.Map;

/**
 * Mod boss bars in their exact colours, with the health numbers inside the bar.
 * <p>
 * Vanilla {@code BossEvent.BossBarColor} is a fixed palette (pink / blue / red / green / yellow / purple / white), so an
 * arbitrary hex colour has to be drawn by hand: {@code BossHealthOverlayMixin} cancels the vanilla bar for these bosses
 * and calls {@link #draw}. A bar is identified by its title key, which the boss entities always use.
 * <p>
 * The bar only carries a 0..1 progress on the wire. The real max health is sent as a hidden translation argument of the
 * title (see {@code io.transfinite_void.util.BossBar}), so the numbers stay exact even after 存在抹除 has permanently
 * lowered the boss' max health; the entity constant is only a fallback for an older server.
 */
public final class CustomBossBars {
	private record Style(int colour, float fallbackMaxHealth) {
	}

	private static final Map<String, Style> BARS = Map.of(
			HugeRobotEntity.BOSS_BAR_KEY, new Style(0xFF64EEFE, HugeRobotEntity.MAX_HEALTH),      // 机械巨人 #64EEFE
			CrystalKnightEntity.BOSS_BAR_KEY, new Style(0xFFFE3299, CrystalKnightEntity.MAX_HEALTH), // 水晶骑士 #FE3299
			CrystalHorseEntity.BOSS_BAR_KEY, new Style(0xFFEE2166, CrystalHorseEntity.MAX_HEALTH));  // 水晶战马 #EE2166

	private static final int BACKGROUND = 0xC0141018;
	private static final int FRAME = 0xFF000000;
	private static final int TEXT = 0xFFFFFFFF;
	/** Vanilla boss bar width, and the tallest height that still clears the next bar's title 19 px lower. */
	private static final int WIDTH = 182;
	private static final int HEIGHT = 10;

	private CustomBossBars() {
	}

	private static Style styleOf(BossEvent bar) {
		if (!(bar.getName().getContents() instanceof TranslatableContents contents)) {
			return null;
		}

		return BARS.get(contents.getKey());
	}

	/** Max health as sent by the server, or -1 when the bar carries no argument. */
	private static int syncedMaxHealth(BossEvent bar) {
		if (!(bar.getName().getContents() instanceof TranslatableContents contents)
				|| contents.getArgs().length == 0) {
			return -1;
		}

		Object argument = contents.getArgs()[0];
		String text = argument instanceof Component component ? component.getString() : String.valueOf(argument);

		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException exception) {
			return -1;
		}
	}

	public static boolean matches(BossEvent bar) {
		return styleOf(bar) != null;
	}

	public static void draw(GuiGraphics graphics, int x, int y, BossEvent bar, Font font) {
		Style style = styleOf(bar);

		if (style == null) {
			return;
		}

		float progress = Mth.clamp(bar.getProgress(), 0.0F, 1.0F);
		int maximum = syncedMaxHealth(bar);

		if (maximum <= 0) {
			maximum = Math.round(style.fallbackMaxHealth());
		}

		int inner = WIDTH - 2;
		int filled = Math.round(inner * progress);

		graphics.fill(x, y, x + WIDTH, y + HEIGHT, FRAME);
		graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, BACKGROUND);

		if (filled > 0) {
			graphics.fill(x + 1, y + 1, x + 1 + filled, y + HEIGHT - 1, style.colour());
		}

		String text = Math.round(maximum * progress) + "/" + maximum;
		int textX = x + (WIDTH - font.width(text)) / 2;

		// crisp 1 px drop shadow so the numbers stay readable on both the light and the dark fills
		graphics.drawString(font, text, textX + 1, y + 2, 0xFF120C14, false);
		graphics.drawString(font, text, textX, y + 1, TEXT, false);
		graphics.drawCenteredString(font, bar.getName(), x + WIDTH / 2, y - 9, TEXT);
	}
}
