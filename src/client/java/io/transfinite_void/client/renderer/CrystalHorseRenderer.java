package io.transfinite_void.client.renderer;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.client.model.CrystalHorseModel;
import io.transfinite_void.entity.CrystalHorseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 水晶战马 — custom crystal warhorse model with gold-trimmed chest and croup plates. */
public class CrystalHorseRenderer extends MobRenderer<CrystalHorseEntity, CrystalHorseModel> {
	private static final ResourceLocation TEXTURE = TransfiniteVoid.id("textures/entity/crystal_horse.png");

	public CrystalHorseRenderer(EntityRendererProvider.Context context) {
		super(context, new CrystalHorseModel(context.bakeLayer(CrystalHorseModel.LAYER)), 1.1F);
	}

	@Override
	public ResourceLocation getTextureLocation(CrystalHorseEntity entity) {
		return TEXTURE;
	}
}
