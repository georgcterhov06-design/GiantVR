package ru.giantvr.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vivecraft.client_vr.provider.ControllerType;
import org.vivecraft.client_vr.render.VRArmRenderer;
import ru.giantvr.client.GiantVRHandRenderer;

/**
 * Replaces Vivecraft's internal arm mesh routine with GiantVR's independent hand mesh.
 * The injection is optional so a different Vivecraft build cannot prevent Minecraft startup.
 */
@Mixin(value = VRArmRenderer.class, remap = false)
public abstract class GiantVRVivecraftArmMixin {
    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void giantvr$renderTrackedHand(ControllerType side, PoseStack poseStack,
                                           MultiBufferSource buffer, int packedLight,
                                           AbstractClientPlayer player, ModelPart rendererArm,
                                           ModelPart rendererArmwear, CallbackInfo ci) {
        poseStack.pushPose();
        poseStack.translate(side == ControllerType.LEFT ? 5.0F / 16.0F : -5.0F / 16.0F,
                2.0F / 16.0F, 0.0F);
        poseStack.scale(2.5F, 2.5F, 2.5F);
        GiantVRHandRenderer.drawPalmInCurrentTransform(
                poseStack, buffer, packedLight, player.getSkinTextureLocation(),
                Vec3.ZERO, 0.0D, 0.0D, 0.0D);
        poseStack.popPose();
        ci.cancel();
    }
}
