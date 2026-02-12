package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.animation.ModAnimations;
import net.elektrosonikai.orcsntrolls.entity.custom.GorthirEntity;
import net.elektrosonikai.orcsntrolls.entity.custom.OrcSoldier1Entity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

// Made with Blockbench 5.0.7
// Exported for Minecraft version 1.17+ for Yarn
// Paste this class into your mod and generate all required imports
public class GorthirModel<T extends GorthirEntity> extends SinglePartEntityModel<T> {
	private final ModelPart root;
	private final ModelPart torso;
	private final ModelPart neck;
	private final ModelPart item_right;
	public GorthirModel(ModelPart root) {
		this.root = root.getChild("root");
		this.torso = this.root.getChild("torso");
		this.neck = this.torso.getChild("neck");
		this.item_right = this.torso.getChild("shoulder_right")
				.getChild("elbow_right").getChild("item_right");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 2.0F, 0.0F));

		ModelPartData torso = root.addChild("torso", ModelPartBuilder.create().uv(0, 23).cuboid(-5.0F, -16.0F, -3.0F, 10.0F, 16.0F, 6.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

		ModelPartData neck = torso.addChild("neck", ModelPartBuilder.create().uv(0, 3).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 12.0F, 8.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(-0.5F, -13.5F, -4.5F, 1.0F, 6.0F, 1.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(-0.5F, -13.5F, 3.5F, 1.0F, 6.0F, 1.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(-3.5F, -11.5F, -4.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(-4.5F, -15.5F, -1.0F, 1.0F, 8.0F, 1.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(2.5F, -11.5F, -4.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.0F))
		.uv(0, 2).cuboid(3.5F, -15.5F, -1.0F, 1.0F, 8.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -18.0F, 0.0F));

		ModelPartData shoulder_right = torso.addChild("shoulder_right", ModelPartBuilder.create().uv(32, 11).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(-7.0F, -14.0F, 0.0F));

		ModelPartData shoulder_spikes_right_r1 = shoulder_right.addChild("shoulder_spikes_right_r1", ModelPartBuilder.create().uv(16, 0).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 7.0F, new Dilation(0.0F)), ModelTransform.of(-3.0F, -5.5F, -2.5F, 0.0F, 0.0F, -0.3927F));

		ModelPartData shoulder_plate_right_r1 = shoulder_right.addChild("shoulder_plate_right_r1", ModelPartBuilder.create().uv(20, 65).cuboid(-2.5F, -4.0F, -1.0F, 5.0F, 4.0F, 7.0F, new Dilation(0.0F)), ModelTransform.of(-0.5F, 0.5F, -2.5F, 0.0F, 0.0F, 0.3927F));

		ModelPartData elbow_right = shoulder_right.addChild("elbow_right", ModelPartBuilder.create().uv(32, 37).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 7.0F, 0.0F));

		ModelPartData item_right = elbow_right.addChild("item_right", ModelPartBuilder.create().uv(-26, -26).cuboid(-1.0F, -1.0F, -26.0F, 2.0F, 2.0F, 28.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 10.0F, 0.0F));

		ModelPartData shoulder_left = torso.addChild("shoulder_left", ModelPartBuilder.create().uv(32, 24).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(7.0F, -14.0F, 0.0F));

		ModelPartData shoulder_spikes_left_r1 = shoulder_left.addChild("shoulder_spikes_left_r1", ModelPartBuilder.create().uv(25, 0).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 7.0F, new Dilation(0.0F)), ModelTransform.of(3.0F, -5.5F, -2.5F, 0.0F, 0.0F, 0.3927F));

		ModelPartData shoulder_plate_left_r1 = shoulder_left.addChild("shoulder_plate_left_r1", ModelPartBuilder.create().uv(20, 76).cuboid(-2.5F, -3.0F, -3.5F, 5.0F, 4.0F, 7.0F, new Dilation(0.0F)), ModelTransform.of(0.5F, -0.5F, 0.0F, 0.0F, 0.0F, -0.3927F));

		ModelPartData elbow_left = shoulder_left.addChild("elbow_left", ModelPartBuilder.create().uv(32, 51).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 7.0F, 0.0F));

		ModelPartData item_left = elbow_left.addChild("item_left", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 10.0F, 0.0F));

		ModelPartData hip_right = torso.addChild("hip_right", ModelPartBuilder.create().uv(0, 45).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(-2.5F, 0.0F, 0.0F));

		ModelPartData knee_right = hip_right.addChild("knee_right", ModelPartBuilder.create().uv(0, 77).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 11.0F, 0.0F));

		ModelPartData hip_left = torso.addChild("hip_left", ModelPartBuilder.create().uv(0, 61).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(2.5F, 0.0F, 0.0F));

		ModelPartData knee_left = hip_left.addChild("knee_left", ModelPartBuilder.create().uv(0, 93).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
		return TexturedModelData.of(modelData, 128, 128);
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

		this.animateMovement(ModAnimations.GORTHIR_WALK, limbSwing, limbSwingAmount, 2f, 2.5f);
		this.updateAnimation(entity.idleAnimationState, ModAnimations.GORTHIR_IDLE, ageInTicks, 1f);
		this.updateAnimation(entity.melee1AnimationState, ModAnimations.GORTHIR_MELEE_1, ageInTicks, 1f);
		this.updateAnimation(entity.melee2AnimationState, ModAnimations.GORTHIR_MELEE_2, ageInTicks, 1f);
		this.updateAnimation(entity.spark1AnimationState, ModAnimations.GORTHIR_SPARK_1, ageInTicks, 1f);
		this.updateAnimation(entity.deathAnimationState, ModAnimations.GORTHIR_DEATH, ageInTicks, 1f);
	}
}