package io.transfinite_void.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.CrystalKnightEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 水晶骑士: vanilla humanoid shape, 1.35x scale so the knight towers over a player. */
public class CrystalKnightRenderer extends MobRenderer<CrystalKnightEntity, HumanoidModel<CrystalKnightEntity>> {
	private static final ResourceLocation TEXTURE = TransfiniteVoid.id("textures/entity/crystal_knight.png");
	private static final float SCALE = 1.35F;

	public CrystalKnightRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 1.0F);
	}

	@Override
	public ResourceLocation getTextureLocation(CrystalKnightEntity entity) {
		return TEXTURE;
	}

	@Override
	protected void scale(CrystalKnightEntity entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(SCALE, SCALE, SCALE);
	}
}
