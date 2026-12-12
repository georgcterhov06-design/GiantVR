package ru.giantvr.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vivecraft.client_vr.render.VRArmRenderer;
import ru.giantvr.client.GiantVRHandRenderer;

/**
 * Replaces Vivecraft's shoulder-attached first-person arm mesh with a compact palm.
 * Vivecraft has already positioned the pose stack for the tracked controller.
 */
@Mixin(value = VRArmRenderer.class, remap = false)
public abstract class GiantVRVivecraftArmMixin {
    @Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true, remap = false)
    private void giantvr$renderRightPalm(PoseStack poseStack, MultiBufferSource buffer,
                                         int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
        poseStack.pushPose();
        poseStack.scale(2.5F, 2.5F, 2.5F); // Vivecraft scales its first-person arm renderer to 0.4.
        GiantVRHandRenderer.drawPalmInCurrentTransform(
                poseStack, buffer, packedLight, player.getSkinTextureLocation(),
                Vec3.ZERO, 0.0D, 0.0D, 0.0D);
        poseStack.popPose();
        ci.cancel();
    }

    @Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true, remap = false)
    private void giantvr$renderLeftPalm(PoseStack poseStack, MultiBufferSource buffer,
                                        int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
        poseStack.pushPose();
        poseStack.scale(2.5F, 2.5F, 2.5F); // Compensate Vivecraft's 0.4 first-person arm scale.
        GiantVRHandRenderer.drawPalmInCurrentTransform(
                poseStack, buffer, packedLight, player.getSkinTextureLocation(),
                Vec3.ZERO, 0.0D, 0.0D, 0.0D);
        poseStack.popPose();
        ci.cancel();
    }
}
