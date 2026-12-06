package io.transfinite_void.client.renderer;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.client.model.CrystalKnightModel;
import io.transfinite_void.entity.CrystalKnightEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 水晶骑士 — custom crystal-plate model (helmet crest, pauldrons, cape), 1.35x the size of a player. */
public class CrystalKnightRenderer extends MobRenderer<CrystalKnightEntity, CrystalKnightModel> {
	private static final ResourceLocation TEXTURE = TransfiniteVoid.id("textures/entity/crystal_knight.png");

	public CrystalKnightRenderer(EntityRendererProvider.Context context) {
		super(context, new CrystalKnightModel(context.bakeLayer(CrystalKnightModel.LAYER)), 1.2F);
	}

	@Override
	public ResourceLocation getTextureLocation(CrystalKnightEntity entity) {
		return TEXTURE;
	}
}
