package ru.giantvr.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.vivecraft.api.client.VRClientAPI;
import org.vivecraft.api.data.VRBodyPartData;
import org.vivecraft.api.data.VRPose;
import ru.giantvr.GiantVR;
import ru.giantvr.VivecraftPoseReader;

/**
 * Renders palm-sized meshes directly at the controller positions.
 * Unlike compressed vanilla arms, these meshes have no shoulder/arm pivot.
 */
@Mod.EventBusSubscriber(modid = GiantVR.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GiantVRHandRenderer {
    private static final float HALF_X = 0.115F;
    private static final float HALF_Y = 0.065F;
    private static final float HALF_Z = 0.15F;

    private GiantVRHandRenderer() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void renderThirdPersonHands(RenderPlayerEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        VivecraftPoseReader.TrackedPose pose = getRenderPose(player);
        if (pose == null) return;

        Vec3 entityPos = player.getPosition(event.getPartialTick());
        float bodyYaw = (float) Math.toRadians(Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot));
        Vec3 left = pose.leftHandPosition().subtract(entityPos).yRot(bodyYaw);
        Vec3 right = pose.rightHandPosition().subtract(entityPos).yRot(bodyYaw);
        ResourceLocation skin = event.getRenderer().getTextureLocation(player);

        drawPalmInCurrentTransform(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                skin, left, pose.leftHandYaw() - bodyYaw, pose.leftHandPitch(), pose.leftHandRoll());
        drawPalmInCurrentTransform(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                skin, right, pose.rightHandYaw() - bodyYaw, pose.rightHandPitch(), pose.rightHandRoll());
    }

    public static VivecraftPoseReader.TrackedPose getRenderPose(AbstractClientPlayer player) {
        return player == Minecraft.getInstance().player
                ? readLocalRenderPose() : VivecraftPoseReader.read(player);
    }

    private static VivecraftPoseReader.TrackedPose readLocalRenderPose() {
        VRPose pose = VRClientAPI.instance().getWorldRenderPose();
        if (pose == null || pose.getHead() == null) return null;
        VRBodyPartData head = pose.getHead();
        VRBodyPartData left = pose.isLeftHanded() ? pose.getMainHand() : pose.getOffHand();
        VRBodyPartData right = pose.isLeftHanded() ? pose.getOffHand() : pose.getMainHand();
        if (left == null || right == null) return null;
        return new VivecraftPoseReader.TrackedPose(
                head.getPos(), head.getYaw(), head.getPitch(), head.getRoll(),
                left.getPos(), left.getYaw(), left.getPitch(), left.getRoll(),
                right.getPos(), right.getYaw(), right.getPitch(), right.getRoll());
    }

    /**
     * Fallback for first-person render pipelines which dispatch Forge's RenderHandEvent.
     * Vivecraft may use its own VRArmRenderer instead; that path is handled separately if needed.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void renderFirstPersonHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        VRPose pose = VRClientAPI.instance().getWorldRenderPose();
        if (pose == null) return;
        VRBodyPartData hand = pose.getHand(event.getHand());
        if (hand == null) return;

        event.setCanceled(true);
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        Vec3 relative = hand.getPos().subtract(camera);
        drawPalmInCurrentTransform(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                mc.player.getSkinTextureLocation(), relative, hand.getYaw(), hand.getPitch(), hand.getRoll());
    }

    public static void drawPalmInCurrentTransform(PoseStack stack, net.minecraft.client.renderer.MultiBufferSource buffers,
                                 int light, ResourceLocation texture, Vec3 pos,
                                 double yaw, double pitch, double roll) {
        stack.pushPose();
        stack.translate(pos.x, pos.y, pos.z);
        stack.mulPose(new Quaternionf().rotationYXZ((float) yaw, (float) pitch, (float) roll));
        Matrix4f matrix = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        // Sample an opaque base-layer arm texel. The texture center can be transparent on player skins.
        float u = 46.5F / 64.0F, v = 22.5F / 64.0F;
        face(out, matrix, light, u, v,  -HALF_X,-HALF_Y,-HALF_Z, HALF_X,-HALF_Y,-HALF_Z, HALF_X,HALF_Y,-HALF_Z, -HALF_X,HALF_Y,-HALF_Z, 0,0,-1);
        face(out, matrix, light, u, v,  HALF_X,-HALF_Y, HALF_Z, -HALF_X,-HALF_Y, HALF_Z, -HALF_X,HALF_Y, HALF_Z, HALF_X,HALF_Y, HALF_Z, 0,0,1);
        face(out, matrix, light, u, v,  -HALF_X,-HALF_Y, HALF_Z, -HALF_X,-HALF_Y,-HALF_Z, -HALF_X,HALF_Y,-HALF_Z, -HALF_X,HALF_Y, HALF_Z, -1,0,0);
        face(out, matrix, light, u, v,  HALF_X,-HALF_Y,-HALF_Z, HALF_X,-HALF_Y, HALF_Z, HALF_X,HALF_Y, HALF_Z, HALF_X,HALF_Y,-HALF_Z, 1,0,0);
        face(out, matrix, light, u, v, -HALF_X, HALF_Y,-HALF_Z, HALF_X, HALF_Y,-HALF_Z, HALF_X, HALF_Y, HALF_Z, -HALF_X, HALF_Y, HALF_Z, 0,1,0);
        face(out, matrix, light, u, v, -HALF_X,-HALF_Y, HALF_Z, HALF_X,-HALF_Y, HALF_Z, HALF_X,-HALF_Y,-HALF_Z, -HALF_X,-HALF_Y,-HALF_Z, 0,-1,0);
        stack.popPose();
    }

    private static void face(VertexConsumer out, Matrix4f m, int light, float u, float v,
                             float ax,float ay,float az, float bx,float by,float bz,
                             float cx,float cy,float cz, float dx,float dy,float dz,
                             float nx,float ny,float nz) {
        vertex(out,m,light,ax,ay,az,u,v,nx,ny,nz);
        vertex(out,m,light,bx,by,bz,u,v,nx,ny,nz);
        vertex(out,m,light,cx,cy,cz,u,v,nx,ny,nz);
        vertex(out,m,light,dx,dy,dz,u,v,nx,ny,nz);
    }

    private static void vertex(VertexConsumer out, Matrix4f m, int light,
                               float x,float y,float z,float u,float v,float nx,float ny,float nz) {
        out.vertex(m,x,y,z).color(255,255,255,255).uv(u,v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx,ny,nz).endVertex();
    }
}
