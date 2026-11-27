package io.transfinite_void.client.mixin;

import io.transfinite_void.util.GearTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 绿晶剑's 存在抹除 line: black glyphs with a white outline.
 * <p>
 * Tooltip text is drawn by {@code ClientTextTooltip#renderText} straight through
 * {@code Font#drawInBatch(FormattedCharSequence, float, float, int, boolean, Matrix4f, MultiBufferSource,
 * Font.DisplayMode, int, int)}, so the line is intercepted there. The tooltip component only carries the
 * {@link GearTooltip#ERASURE_MARKER} style tag; the actual look comes from vanilla's own eight-direction outline
 * renderer, {@code Font#drawInBatch8xOutline} (text colour, then outline colour).
 */
@Mixin(Font.class)
public abstract class FontMixin {
	private static final int ERASURE_TEXT = 0xFF000000;
	private static final int ERASURE_OUTLINE = 0xFFFFFFFF;

	@Inject(method = "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
			at = @At("HEAD"),
			cancellable = true)
	private void transfiniteVoid$outlinedErasureLine(FormattedCharSequence text, float x, float y, int colour,
			boolean dropShadow, Matrix4f matrix, MultiBufferSource buffer, Font.DisplayMode displayMode,
			int backgroundColor, int packedLight, CallbackInfoReturnable<Integer> cir) {
		if (!GearTooltip.isErasureLine(text)) {
			return;
		}

		Font font = (Font) (Object) this;
		font.drawInBatch8xOutline(text, x, y, ERASURE_TEXT, ERASURE_OUTLINE, matrix, buffer, packedLight);
		cir.setReturnValue(font.width(text));
	}
}
