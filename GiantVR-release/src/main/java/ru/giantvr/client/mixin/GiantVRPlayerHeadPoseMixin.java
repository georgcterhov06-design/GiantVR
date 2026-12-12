package ru.giantvr.client.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.giantvr.VivecraftPoseReader;
import ru.giantvr.client.GiantVRHandRenderer;

/**
 * Applies the headset pose after vanilla model animation has finished.
 * PlayerRenderer's Pre event runs before setupAnim, so rotations assigned there
 * are overwritten by vanilla; this tail injection fixes that ordering.
 */
@Mixin(HumanoidModel.class)
public abstract class GiantVRPlayerHeadPoseMixin {
    @Inject(method = "setupAnim", at = @At("TAIL"), remap = false)
    private void giantvr$applyTrackedHeadPose(LivingEntity entity,
                                               float limbSwing, float limbSwingAmount,
                                               float ageInTicks, float netHeadYaw,
                                               float headPitch, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayer player)) return;

        VivecraftPoseReader.TrackedPose pose = GiantVRHandRenderer.getRenderPose(player);
        if (pose == null) return;

        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        Vec3 entityPos = player.getPosition(1.0F);
        float bodyYaw = (float) Math.toRadians(Mth.rotLerp(1.0F, player.yBodyRotO, player.yBodyRot));
        Vec3 local = pose.headPosition().subtract(entityPos).yRot(bodyYaw);

        model.head.setPos((float) (local.x * 16.0D),
                (float) (-local.y * 16.0D), (float) (-local.z * 16.0D));
        model.head.yRot = (float) (pose.headYaw() - bodyYaw);
        model.head.xRot = (float) pose.headPitch();
        model.head.zRot = (float) pose.headRoll();
    }
}
