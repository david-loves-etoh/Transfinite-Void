package io.transfinite_void.client.renderer;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.client.model.HugeRobotModel;
import io.transfinite_void.entity.HugeRobotEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HugeRobotRenderer extends MobRenderer<HugeRobotEntity, HugeRobotModel> {
	private static final ResourceLocation TEXTURE = TransfiniteVoid.id("textures/entity/huge_robot.png");

	public HugeRobotRenderer(EntityRendererProvider.Context context) {
		super(context, new HugeRobotModel(context.bakeLayer(HugeRobotModel.LAYER)), 2.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(HugeRobotEntity entity) {
		return TEXTURE;
	}
}
