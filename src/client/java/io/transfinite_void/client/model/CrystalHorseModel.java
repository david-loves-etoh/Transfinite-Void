package io.transfinite_void.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.entity.CrystalHorseEntity;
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
 * 水晶战马 model — a crystal warhorse with a saddle, a gold-trimmed chest plate and croup plate, a shard mane and a
 * long crystal tail. Feet sit at y = 24, so the renderer's ground offset puts it on the floor.
 */
public class CrystalHorseModel extends EntityModel<CrystalHorseEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TransfiniteVoid.id("crystal_horse"), "main");

	private final ModelPart root;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;
	private final ModelPart rightBackLeg;
	private final ModelPart leftBackLeg;

	public CrystalHorseModel(ModelPart root) {
		this.root = root;
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.tail = root.getChild("tail");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
		this.rightBackLeg = root.getChild("right_back_leg");
		this.leftBackLeg = root.getChild("left_back_leg");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -9.0F, -9.0F, 13, 9, 19),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		root.addOrReplaceChild("saddle",
				CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, -2.0F, -4.0F, 8, 2, 8),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		root.addOrReplaceChild("chest_plate",
				CubeListBuilder.create().texOffs(96, 0).addBox(-7.0F, -6.0F, -1.0F, 14, 6, 2),
				PartPose.offset(0.0F, 16.0F, -10.0F));
		root.addOrReplaceChild("croup_plate",
				CubeListBuilder.create().texOffs(0, 47).addBox(-7.0F, -5.0F, -1.0F, 14, 5, 2),
				PartPose.offset(0.0F, 16.0F, 10.0F));

		PartDefinition neck = root.addOrReplaceChild("neck",
				CubeListBuilder.create().texOffs(32, 47).addBox(-2.5F, -10.0F, -2.5F, 5, 10, 5),
				PartPose.offset(0.0F, 9.0F, -7.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(52, 47).addBox(-2.5F, -5.0F, -8.0F, 5, 5, 8),
				PartPose.offset(0.0F, -10.0F, -1.5F));
		head.addOrReplaceChild("right_ear",
				CubeListBuilder.create().texOffs(78, 47).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 2),
				PartPose.offset(1.5F, -4.0F, -1.0F));
		head.addOrReplaceChild("left_ear",
				CubeListBuilder.create().texOffs(86, 47).addBox(-1.0F, -2.0F, -1.0F, 2, 2, 2),
				PartPose.offset(-1.5F, -4.0F, -1.0F));
		head.addOrReplaceChild("mane",
				CubeListBuilder.create().texOffs(94, 47).addBox(-1.0F, -6.0F, -2.0F, 2, 8, 2),
				PartPose.offset(0.0F, 0.0F, 2.5F));

		root.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(102, 47).addBox(-2.0F, 0.0F, 0.0F, 4, 12, 4),
				PartPose.offset(0.0F, 14.0F, 10.0F));
		root.addOrReplaceChild("right_front_leg",
				CubeListBuilder.create().texOffs(0, 68).addBox(-2.0F, -8.0F, -2.0F, 4, 8, 4),
				PartPose.offset(5.0F, 24.0F, -7.0F));
		root.addOrReplaceChild("left_front_leg",
				CubeListBuilder.create().texOffs(16, 68).addBox(-2.0F, -8.0F, -2.0F, 4, 8, 4),
				PartPose.offset(-5.0F, 24.0F, -7.0F));
		root.addOrReplaceChild("right_back_leg",
				CubeListBuilder.create().texOffs(32, 68).addBox(-2.0F, -8.0F, -2.0F, 4, 8, 4),
				PartPose.offset(5.0F, 24.0F, 7.0F));
		root.addOrReplaceChild("left_back_leg",
				CubeListBuilder.create().texOffs(48, 68).addBox(-2.0F, -8.0F, -2.0F, 4, 8, 4),
				PartPose.offset(-5.0F, 24.0F, 7.0F));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CrystalHorseEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
		float walk = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
		this.rightFrontLeg.xRot = walk;
		this.leftFrontLeg.xRot = -walk;
		this.rightBackLeg.xRot = -walk;
		this.leftBackLeg.xRot = walk;

		this.neck.xRot = headPitch * (float) (Math.PI / 180.0) * 0.5F + 0.06F;
		this.neck.yRot = netHeadYaw * (float) (Math.PI / 180.0) * 0.4F;
		this.head.xRot = -0.10F + Mth.cos(ageInTicks * 0.08F) * 0.03F;

		this.tail.xRot = 0.18F + Mth.cos(ageInTicks * 0.12F) * 0.10F;
		this.tail.zRot = Mth.cos(ageInTicks * 0.07F) * 0.12F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
			int colour) {
		this.root.render(poseStack, buffer, packedLight, packedOverlay, colour);
	}
}
