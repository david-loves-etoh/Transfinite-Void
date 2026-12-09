package io.transfinite_void.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.util.Mth;

/**
 * 机械巨人 model — a 5-block mech built from 36 plates: layered helmet with a visor, brow ridge, antenna and ear vents;
 * a broad chest with a collar, abdomen bands, pelvis and four hip skirt plates; two back thruster pods; shoulder pads
 * with fins, articulated arms (upper arm, elbow joint, forearm and fist) and legs with knee guards, shins and feet.
 * <p>
 * Feet sit at y = 24 and the top at y = -56 (80 units = 5 blocks), matching the renderer's ground offset.
 */
public class HugeRobotModel extends EntityModel<HugeRobotEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TransfiniteVoid.id("huge_robot"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart chest;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public HugeRobotModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.chest = root.getChild("chest");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-7.0F, -14.0F, -7.0F, 14, 13, 14)
						.texOffs(56, 0).addBox(-6.0F, -10.0F, -8.0F, 12, 3, 1)
						.texOffs(82, 0).addBox(-7.5F, -16.0F, -7.5F, 15, 2, 15)
						.texOffs(142, 0).addBox(-1.0F, -19.0F, -1.0F, 2, 3, 2)
						.texOffs(150, 0).addBox(-9.0F, -10.0F, -4.0F, 2, 5, 8)
						.texOffs(170, 0).addBox(7.0F, -10.0F, -4.0F, 2, 5, 8),
				PartPose.offset(0.0F, -36.0F, 0.0F));

		PartDefinition chest = root.addOrReplaceChild("chest",
				CubeListBuilder.create()
						.texOffs(0, 41).addBox(-11.0F, -36.0F, -7.0F, 22, 16, 14)
						.texOffs(72, 41).addBox(-9.0F, -38.0F, -5.0F, 18, 2, 10)
						.texOffs(128, 41).addBox(-8.0F, -20.0F, -5.0F, 16, 7, 10)
						.texOffs(180, 41).addBox(-9.0F, -13.0F, -6.0F, 18, 7, 12)
						.texOffs(0, 85).addBox(-6.0F, -6.0F, -7.0F, 12, 6, 1)
						.texOffs(26, 85).addBox(-6.0F, -6.0F, 6.0F, 12, 6, 1)
						.texOffs(52, 85).addBox(-11.0F, -6.0F, -5.0F, 2, 6, 10)
						.texOffs(76, 85).addBox(9.0F, -6.0F, -5.0F, 2, 6, 10)
						.texOffs(100, 85).addBox(-7.0F, -34.0F, 7.0F, 5, 10, 2)
						.texOffs(114, 85).addBox(2.0F, -34.0F, 7.0F, 5, 10, 2),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(128, 85).addBox(-2.0F, -4.0F, -6.0F, 7, 8, 12)
						.texOffs(166, 85).addBox(0.0F, -8.0F, -4.0F, 4, 4, 8)
						.texOffs(190, 85).addBox(0.0F, 4.0F, -3.5F, 5, 12, 7)
						.texOffs(214, 85).addBox(0.0F, 16.0F, -4.0F, 5, 3, 8)
						.texOffs(0, 117).addBox(0.0F, 19.0F, -4.5F, 6, 12, 9)
						.texOffs(30, 117).addBox(0.0F, 31.0F, -4.0F, 6, 6, 8),
				PartPose.offset(13.0F, -34.0F, 0.0F));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(200, 117).addBox(-5.0F, -4.0F, -6.0F, 7, 8, 12)
						.texOffs(0, 149).addBox(-4.0F, -8.0F, -4.0F, 4, 4, 8)
						.texOffs(24, 149).addBox(-5.0F, 4.0F, -3.5F, 5, 12, 7)
						.texOffs(48, 149).addBox(-5.0F, 16.0F, -4.0F, 5, 3, 8)
						.texOffs(74, 149).addBox(-5.5F, 19.0F, -4.5F, 6, 12, 9)
						.texOffs(104, 149).addBox(-6.0F, 31.0F, -4.0F, 6, 6, 8),
				PartPose.offset(-13.0F, -34.0F, 0.0F));

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(58, 117).addBox(-4.0F, 0.0F, -4.0F, 8, 12, 8)
						.texOffs(90, 117).addBox(-4.5F, 12.0F, -4.5F, 9, 4, 9)
						.texOffs(126, 117).addBox(-4.0F, 16.0F, -4.0F, 8, 6, 8)
						.texOffs(158, 117).addBox(-5.0F, 22.0F, -5.0F, 10, 2, 11),
				PartPose.offset(6.0F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(132, 149).addBox(-4.0F, 0.0F, -4.0F, 8, 12, 8)
						.texOffs(164, 149).addBox(-4.5F, 12.0F, -4.5F, 9, 4, 9)
						.texOffs(200, 149).addBox(-4.0F, 16.0F, -4.0F, 8, 6, 8)
						.texOffs(0, 179).addBox(-5.0F, 22.0F, -5.0F, 10, 2, 11),
				PartPose.offset(-6.0F, 0.0F, 0.0F));

		return LayerDefinition.create(mesh, 256, 256);
	}

	@Override
	public void setupAnim(HugeRobotEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
		this.head.xRot = headPitch * (float) (Math.PI / 180.0) * 0.8F;

		float swing = Mth.cos(limbSwing * 0.65F) * 1.05F * limbSwingAmount;
		this.rightLeg.xRot = swing;
		this.leftLeg.xRot = -swing;
		this.rightArm.xRot = -swing * 0.7F;
		this.leftArm.xRot = swing * 0.7F;
		this.rightArm.zRot = 0.05F;
		this.leftArm.zRot = -0.05F;

		// heavy idle: the chest rises and sinks a little, the head follows with a delay
		float idle = Mth.cos(ageInTicks * 0.05F);
		this.chest.y = idle * 0.35F;
		this.head.y = -36.0F + idle * 0.5F;
		this.chest.xRot = idle * 0.012F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
			int colour) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, colour);
	}
}
