package io.transfinite_void.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.CrystalKnightEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 水晶骑士 model — crystal plate armour, pauldrons, a crested helmet and a cape, 41 model units (about 2.6 blocks)
 * tall. Feet sit at y = 24 and the shoulder line at y = 0, matching the vanilla humanoid convention, so the renderer's
 * ground offset puts the knight exactly on the floor.
 */
public class CrystalKnightModel extends EntityModel<CrystalKnightEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TransfiniteVoid.id("crystal_knight"), "main");

	private final ModelPart root;
	private final ModelPart helmet;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart cape;

	public CrystalKnightModel(ModelPart root) {
		this.root = root;
		this.helmet = root.getChild("helmet");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.cape = root.getChild("cape");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -13.0F, -2.5F, 5, 13, 5),
				PartPose.offset(3.2F, 24.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(20, 0).addBox(-2.5F, -13.0F, -2.5F, 5, 13, 5),
				PartPose.offset(-3.2F, 24.0F, 0.0F));
		root.addOrReplaceChild("skirt",
				CubeListBuilder.create().texOffs(40, 0).addBox(-6.0F, -4.0F, -4.5F, 12, 4, 9),
				PartPose.offset(0.0F, 11.0F, 0.0F));
		root.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(82, 0).addBox(-5.0F, -14.0F, -2.5F, 10, 14, 5),
				PartPose.offset(0.0F, 11.0F, 0.0F));

		PartDefinition rightArm = root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(0, 24).addBox(-2.5F, -13.0F, -2.5F, 5, 13, 5),
				PartPose.offset(7.0F, 9.0F, 0.0F));
		rightArm.addOrReplaceChild("right_pauldron",
				CubeListBuilder.create().texOffs(40, 24).addBox(-4.0F, -4.0F, -4.0F, 8, 4, 8),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition leftArm = root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(20, 24).addBox(-2.5F, -13.0F, -2.5F, 5, 13, 5),
				PartPose.offset(-7.0F, 9.0F, 0.0F));
		leftArm.addOrReplaceChild("left_pauldron",
				CubeListBuilder.create().texOffs(72, 24).addBox(-4.0F, -4.0F, -4.0F, 8, 4, 8),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition helmet = root.addOrReplaceChild("helmet",
				CubeListBuilder.create().texOffs(0, 47).addBox(-5.0F, -10.0F, -5.0F, 10, 10, 10),
				PartPose.offset(0.0F, -3.0F, 0.0F));
		helmet.addOrReplaceChild("crest",
				CubeListBuilder.create().texOffs(40, 47).addBox(-1.0F, -4.0F, -5.0F, 2, 4, 10),
				PartPose.offset(0.0F, -10.0F, 0.0F));

		root.addOrReplaceChild("cape",
				CubeListBuilder.create().texOffs(64, 47).addBox(-5.0F, 0.0F, 0.0F, 10, 18, 1),
				PartPose.offset(0.0F, -3.0F, 3.0F));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CrystalKnightEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
		this.helmet.yRot = netHeadYaw * (float) (Math.PI / 180.0);
		this.helmet.xRot = headPitch * (float) (Math.PI / 180.0);

		float swing = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
		this.rightLeg.xRot = swing;
		this.leftLeg.xRot = -swing;
		this.rightArm.xRot = -swing * 0.6F;
		this.leftArm.xRot = swing * 0.6F;
		this.rightArm.zRot = 0.05F;
		this.leftArm.zRot = -0.05F;

		this.cape.xRot = -0.08F + Mth.cos(ageInTicks * 0.09F) * 0.05F * (0.5F + limbSwingAmount);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
			int colour) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, colour);
	}
}
