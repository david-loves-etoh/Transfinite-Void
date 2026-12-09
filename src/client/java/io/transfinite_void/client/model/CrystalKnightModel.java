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
 * 水晶骑士 model — 36 crystal plates (2.56 blocks tall): crested helmet with a visor, brow gem and cheek guards; gorget,
 * breastplate with a glowing gem, abdomen plates, belt and a back plate; four tasset plates; layered pauldrons, bracers
 * and gauntlets; thigh, knee guard, greave and sabaton; and a two-segment cape that trails behind.
 * <p>
 * Feet sit at y = 24, matching the renderer's ground offset.
 */
public class CrystalKnightModel extends EntityModel<CrystalKnightEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TransfiniteVoid.id("crystal_knight"), "main");

	private final ModelPart root;
	private final ModelPart helmet;
	private final ModelPart cape;
	private final ModelPart capeLower;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public CrystalKnightModel(ModelPart root) {
		this.root = root;
		this.helmet = root.getChild("helmet");
		this.cape = root.getChild("cape");
		this.capeLower = this.cape.getChild("cape_lower");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("helmet",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.5F, -9.0F, -4.5F, 9, 9, 9)
						.texOffs(36, 0).addBox(-4.0F, -6.0F, -5.0F, 8, 3, 1)
						.texOffs(54, 0).addBox(-5.0F, -8.0F, -5.0F, 10, 2, 10)
						.texOffs(94, 0).addBox(-0.8F, -13.0F, -5.0F, 2, 4, 9)
						.texOffs(116, 0).addBox(-5.0F, -4.0F, -4.0F, 2, 4, 6)
						.texOffs(132, 0).addBox(3.5F, -4.0F, -4.0F, 2, 4, 6)
						.texOffs(148, 0).addBox(-1.5F, -10.0F, 4.0F, 3, 6, 2),
				PartPose.offset(0.0F, -4.0F, 0.0F));

		root.addOrReplaceChild("torso",
				CubeListBuilder.create()
						.texOffs(158, 0).addBox(-5.5F, -12.0F, -3.5F, 11, 9, 7)
						.texOffs(194, 0).addBox(-4.0F, -13.0F, -3.0F, 8, 2, 6)
						.texOffs(222, 0).addBox(-4.5F, -3.0F, -3.0F, 9, 5, 6)
						.texOffs(0, 27).addBox(-5.0F, 2.0F, -3.5F, 10, 2, 7)
						.texOffs(34, 27).addBox(-4.0F, -11.0F, 3.0F, 8, 13, 1)
						.texOffs(52, 27).addBox(-4.0F, 4.0F, -3.2F, 8, 4, 1)
						.texOffs(70, 27).addBox(-4.0F, 4.0F, 2.2F, 8, 4, 1)
						.texOffs(88, 27).addBox(-6.5F, 4.0F, -2.5F, 2, 4, 5)
						.texOffs(102, 27).addBox(4.5F, 4.0F, -2.5F, 2, 4, 5),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cape = root.addOrReplaceChild("cape",
				CubeListBuilder.create()
						.texOffs(116, 27).addBox(-5.0F, 0.0F, 0.0F, 10, 10, 1),
				PartPose.offset(0.0F, -12.0F, 3.4F));
		cape.addOrReplaceChild("cape_lower",
				CubeListBuilder.create()
						.texOffs(138, 27).addBox(-5.5F, 0.0F, 0.0F, 11, 12, 1),
				PartPose.offset(0.0F, 10.0F, 0.3F));

		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(162, 27).addBox(-1.0F, -3.0F, -4.0F, 4, 5, 8)
						.texOffs(186, 27).addBox(-1.0F, 2.0F, -3.5F, 4, 2, 7)
						.texOffs(208, 27).addBox(-0.5F, 2.0F, -2.0F, 2, 7, 4)
						.texOffs(220, 27).addBox(-1.0F, 9.0F, -2.5F, 4, 6, 5)
						.texOffs(238, 27).addBox(-1.0F, 15.0F, -2.5F, 4, 3, 5),
				PartPose.offset(6.0F, -10.0F, 0.0F));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(70, 48).addBox(-3.5F, -3.0F, -4.0F, 4, 5, 8)
						.texOffs(94, 48).addBox(-3.0F, 2.0F, -3.5F, 4, 2, 7)
						.texOffs(116, 48).addBox(-2.0F, 2.0F, -2.0F, 2, 7, 4)
						.texOffs(128, 48).addBox(-2.5F, 9.0F, -2.5F, 4, 6, 5)
						.texOffs(146, 48).addBox(-2.5F, 15.0F, -2.5F, 4, 3, 5),
				PartPose.offset(-6.0F, -10.0F, 0.0F));

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(0, 48).addBox(-1.5F, 0.0F, -2.2F, 3, 7, 4)
						.texOffs(14, 48).addBox(-2.0F, 7.0F, -2.8F, 4, 2, 6)
						.texOffs(34, 48).addBox(-1.5F, 9.0F, -2.4F, 3, 5, 5)
						.texOffs(50, 48).addBox(-2.0F, 14.0F, -3.0F, 4, 2, 6),
				PartPose.offset(3.0F, 8.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(164, 48).addBox(-1.5F, 0.0F, -2.2F, 3, 7, 4)
						.texOffs(178, 48).addBox(-2.0F, 7.0F, -2.8F, 4, 2, 6)
						.texOffs(198, 48).addBox(-1.5F, 9.0F, -2.4F, 3, 5, 5)
						.texOffs(214, 48).addBox(-2.0F, 14.0F, -3.0F, 4, 2, 6),
				PartPose.offset(-3.0F, 8.0F, 0.0F));

		return LayerDefinition.create(mesh, 256, 256);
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
		this.rightArm.zRot = 0.04F;
		this.leftArm.zRot = -0.04F;

		float sway = Mth.cos(ageInTicks * 0.09F);
		this.cape.xRot = -0.06F + sway * 0.05F * (0.5F + limbSwingAmount);
		this.capeLower.xRot = -0.03F + Mth.cos(ageInTicks * 0.09F + 0.9F) * 0.07F * (0.5F + limbSwingAmount);
		this.capeLower.zRot = sway * 0.04F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
			int colour) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, colour);
	}
}
