package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.animation.ModAnimations;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.custom.OrcSoldier1Entity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

// Made with Blockbench 5.0.7
// Exported for Minecraft version 1.17+ for Yarn
// Paste this class into your mod and generate all required imports
public class CaveTroll1Model<T extends CaveTroll1Entity> extends SinglePartEntityModel<T> {
	private final ModelPart root;
	private final ModelPart torso;
	private final ModelPart neck;
	private final TrollDigPose digPose;
	public CaveTroll1Model(ModelPart root) {
		this.root = root.getChild("root");
		this.torso = this.root.getChild("torso");
		this.neck = this.torso.getChild("neck");
		this.digPose = new TrollDigPose(this, this.root);
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -12.0F, 0.0F));

		ModelPartData torso = root.addChild("torso", ModelPartBuilder.create().uv(0, 94).cuboid(-22.0F, -24.0F, -12.0F, 22.0F, 24.0F, 24.0F, new Dilation(0.0F))
				.uv(92, 98).cuboid(0.0F, -24.0F, -12.0F, 22.0F, 24.0F, 24.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

		ModelPartData neck = torso.addChild("neck", ModelPartBuilder.create().uv(0, 0).cuboid(-10.0F, -10.0F, -20.0F, 20.0F, 20.0F, 20.0F, new Dilation(0.0F))
				.uv(64, 40).cuboid(6.0F, -4.0F, -22.0F, 6.0F, 6.0F, 6.0F, new Dilation(0.0F))
				.uv(40, 40).cuboid(-12.0F, -4.0F, -22.0F, 6.0F, 6.0F, 6.0F, new Dilation(0.0F))
				.uv(0, 40).cuboid(-5.0F, 2.0F, -22.0F, 10.0F, 10.0F, 10.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -46.0F, -12.0F));

		ModelPartData torso_upper = torso.addChild("torso_upper", ModelPartBuilder.create().uv(80, 0).cuboid(-24.0F, -16.0F, -12.0F, 24.0F, 16.0F, 24.0F, new Dilation(0.0F))
				.uv(152, 16).cuboid(0.0F, -16.0F, -12.0F, 24.0F, 16.0F, 24.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -38.0F, 0.0F));

		ModelPartData chest = torso.addChild("chest", ModelPartBuilder.create().uv(12, 52).cuboid(-26.0F, -14.0F, -14.0F, 26.0F, 14.0F, 28.0F, new Dilation(0.0F))
				.uv(120, 56).cuboid(0.0F, -14.0F, -14.0F, 26.0F, 14.0F, 28.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -24.0F, 0.0F));

		ModelPartData shoulder_right = torso.addChild("shoulder_right", ModelPartBuilder.create().uv(128, 146).cuboid(-8.0F, -8.0F, -8.0F, 16.0F, 28.0F, 16.0F, new Dilation(0.0F)), ModelTransform.pivot(-32.0F, -46.0F, 2.0F));

		ModelPartData elbow_right = shoulder_right.addChild("elbow_right", ModelPartBuilder.create().uv(192, 98).cuboid(-8.0F, 0.0F, -8.0F, 16.0F, 30.0F, 16.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 20.0F, 0.0F));

		ModelPartData item_right = elbow_right.addChild("item_right", ModelPartBuilder.create().uv(184, 153).cuboid(-1.0F, -1.0F, -24.0F, 2.0F, 2.0F, 32.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 30.0F, 0.0F));

		ModelPartData shoulder_left = torso.addChild("shoulder_left", ModelPartBuilder.create().uv(192, 190).cuboid(-8.0F, -8.0F, -8.0F, 16.0F, 28.0F, 16.0F, new Dilation(0.0F)), ModelTransform.pivot(32.0F, -46.0F, 2.0F));

		ModelPartData elbow_left = shoulder_left.addChild("elbow_left", ModelPartBuilder.create().uv(192, 144).cuboid(-8.0F, 0.0F, -8.0F, 16.0F, 30.0F, 16.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 20.0F, 0.0F));

		ModelPartData item_left = elbow_left.addChild("item_left", ModelPartBuilder.create().uv(14, 22).cuboid(-1.0F, -1.0F, -24.0F, 2.0F, 2.0F, 32.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 30.0F, 0.0F));

		ModelPartData hip_right = torso.addChild("hip_right", ModelPartBuilder.create().uv(136, 192).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 16.0F, 14.0F, new Dilation(0.0F)), ModelTransform.pivot(-12.0F, 0.0F, 2.0F));

		ModelPartData knee_right = hip_right.addChild("knee_right", ModelPartBuilder.create().uv(80, 176).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 20.0F, 14.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 16.0F, 0.0F));

		ModelPartData hip_left = torso.addChild("hip_left", ModelPartBuilder.create().uv(136, 224).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 16.0F, 14.0F, new Dilation(0.0F)), ModelTransform.pivot(12.0F, 0.0F, 2.0F));

		ModelPartData knee_left = hip_left.addChild("knee_left", ModelPartBuilder.create().uv(80, 210).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 20.0F, 14.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 16.0F, 0.0F));
		return TexturedModelData.of(modelData, 256, 256);
	}
	@Override
	public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
		root.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart getPart() {
		return root;
	}

	private void setHeadAngles(float headYaw, float headPitch) {
		headYaw = MathHelper.clamp(headYaw, -30.0F, 30.0F);
		headPitch = MathHelper.clamp(headPitch, -25.0F, 45.0F);

		this.neck.yaw = headYaw * 0.017453292F;
		this.neck.pitch = headPitch * 0.017453292F;
	}

	@Override
	public void setAngles(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);
		this.setHeadAngles(netHeadYaw, headPitch);

		this.animateMovement(ModAnimations.CAVE_TROLL_1_WALK, limbSwing, limbSwingAmount, 2f, 2.5f);
		this.updateAnimation(entity.idleAnimationState, ModAnimations.CAVE_TROLL_1_IDLE, ageInTicks, 1f);
		this.updateAnimation(entity.attackAnimationState, ModAnimations.CAVE_TROLL_1_MELEE_1, ageInTicks, 1f);
		this.updateAnimation(entity.sitAnimationState, ModAnimations.CAVE_TROLL_1_SIT, ageInTicks, 1f);
		this.updateAnimation(entity.jumpAnimationState, ModAnimations.CAVE_TROLL_1_JUMP, ageInTicks, 1f);
		this.updateAnimation(entity.landAnimationState, ModAnimations.CAVE_TROLL_1_LAND, ageInTicks, 1f);
		this.updateAnimation(entity.begAnimationState, ModAnimations.CAVE_TROLL_1_BEG, ageInTicks, 1f);

		entity.mineAnimationState.update(ageInTicks, 1f);
		entity.mineAnimationState.run(state -> {
			Entity rider = entity.getFirstPassenger();
			float viewPitch = rider == null ? 0f : rider.getPitch(ageInTicks - entity.age);
			this.digPose.apply(state.getTimeRunning(), Math.min(limbSwingAmount * 2.5f, 1f), viewPitch);
		});
	}

	/** Moves the matrices to the item_right bone, in its current pose. */
	public void moveToRightItem(MatrixStack matrices) {
		ModelPart shoulder = this.torso.getChild("shoulder_right");
		ModelPart elbow = shoulder.getChild("elbow_right");
		for (ModelPart part : new ModelPart[]{this.root, this.torso, shoulder, elbow, elbow.getChild("item_right")}) {
			part.rotate(matrices);
		}
	}
}