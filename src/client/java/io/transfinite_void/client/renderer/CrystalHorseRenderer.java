package io.transfinite_void.client.renderer;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.CrystalHorseEntity;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 水晶战马: vanilla horse shape (skeleton horse layer, so it reads as bone-and-crystal). */
public class CrystalHorseRenderer extends MobRenderer<CrystalHorseEntity, HorseModel<CrystalHorseEntity>> {
	private static final ResourceLocation TEXTURE = TransfiniteVoid.id("textures/entity/crystal_horse.png");

	public CrystalHorseRenderer(EntityRendererProvider.Context context) {
		super(context, new HorseModel<>(context.bakeLayer(ModelLayers.SKELETON_HORSE)), 1.1F);
	}

	@Override
	public ResourceLocation getTextureLocation(CrystalHorseEntity entity) {
		return TEXTURE;
	}
}
