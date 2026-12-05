package io.transfinite_void.client.model;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.HugeRobotEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * 机械巨人 model — 80 model units (= 5 blocks) from the feet at y = 24 up to the head top at y = -56, following the
 * vanilla humanoid convention (hip at y = 0, feet at y = 24, positive y downwards).
 */
public class HugeRobotModel extends EntityModel<HugeRobotEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TransfiniteVoid.id("huge_robot"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public HugeRobotModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// torso: 20 x 36 x 12 units, hips at y = 0
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -36.0F, -6.0F, 20, 36, 12),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		// head: 16 x 16 x 16 units on top of the torso (top at y = -56)
		root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 48).addBox(-8.0F, -16.0F, -8.0F, 16, 16, 16),
				PartPose.offset(0.0F, -40.0F, 0.0F));
		// glowing eyes: thin boxes sticking out of the head's front face
		root.addOrReplaceChild("right_eye",
				CubeListBuilder.create().texOffs(96, 0).addBox(1.0F, -11.0F, -9.0F, 3, 3, 1),
				PartPose.offset(0.0F, -40.0F, 0.0F));
		root.addOrReplaceChild("left_eye",
				CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, -11.0F, -9.0F, 3, 3, 1),
				PartPose.offset(0.0F, -40.0F, 0.0F));
		// arms: 6 x 30 x 6 units hanging from the shoulders
		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(0, 80).addBox(-3.0F, 0.0F, -3.0F, 6, 30, 6),
				PartPose.offset(-11.0F, -32.0F, 0.0F));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(24, 80).addBox(-3.0F, 0.0F, -3.0F, 6, 30, 6),
				PartPose.offset(11.0F, -32.0F, 0.0F));
		// legs: 6 x 28 x 6 units, feet on the ground at y = 24
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(48, 80).addBox(-3.0F, -28.0F, -3.0F, 6, 28, 6),
				PartPose.offset(-5.0F, 24.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(72, 80).addBox(-3.0F, -28.0F, -3.0F, 6, 28, 6),
				PartPose.offset(5.0F, 24.0F, 0.0F));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(HugeRobotEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
		this.head.xRot = headPitch * (float) (Math.PI / 180.0);

		this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
		this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;

		this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.8F * limbSwingAmount;
		this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
			int colour) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, colour);
	}
}
