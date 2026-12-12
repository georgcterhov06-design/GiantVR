package ru.giantvr.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import ru.giantvr.GiantVR;
import ru.giantvr.VivecraftPoseReader;

/**
 * Third-person representation of Vivecraft players:
 * only head and both arms remain visible, scaled ten times and positioned
 * from the networked Vivecraft tracking pose.
 *
 * The model's original state is restored after every render so vanilla
 * players and other entities are not affected by the temporary changes.
 */
@Mod.EventBusSubscriber(modid = GiantVR.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GiantVRPlayerRenderer {
    private static final float SCALE = 10.0F;

    private GiantVRPlayerRenderer() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPre(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;

        VivecraftPoseReader.TrackedPose pose = VivecraftPoseReader.read(player);
        if (pose == null) return;

        PlayerModel<?> model = event.getRenderer().getModel();
        ModelSnapshot snapshot = new ModelSnapshot(model);

        // Hide everything except the head and the two arms (including their
        // skin overlays). Legs/torso are hidden, not merely made transparent.
        model.body.visible = false;
        model.leftLeg.visible = false;
        model.rightLeg.visible = false;
        model.jacket.visible = false;
        model.leftPants.visible = false;
        model.rightPants.visible = false;

        model.head.visible = true;
        model.hat.visible = true;
        model.leftArm.visible = true;
        model.rightArm.visible = true;
        model.leftSleeve.visible = true;
        model.rightSleeve.visible = true;

        Vec3 entityPos = player.getPosition(event.getPartialTick());
        float bodyYawDegrees = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
        float bodyYawRadians = (float) Math.toRadians(bodyYawDegrees);

        setTrackedPart(model.head, pose.headPosition(), pose.headYaw(), pose.headPitch(),
                pose.headRoll(), entityPos, bodyYawRadians);
        setTrackedPart(model.hat, pose.headPosition(), pose.headYaw(), pose.headPitch(),
                pose.headRoll(), entityPos, bodyYawRadians);
        setTrackedPart(model.leftArm, pose.leftHandPosition(), pose.leftHandYaw(),
                pose.leftHandPitch(), pose.leftHandRoll(), entityPos, bodyYawRadians);
        setTrackedPart(model.leftSleeve, pose.leftHandPosition(), pose.leftHandYaw(),
                pose.leftHandPitch(), pose.leftHandRoll(), entityPos, bodyYawRadians);
        setTrackedPart(model.rightArm, pose.rightHandPosition(), pose.rightHandYaw(),
                pose.rightHandPitch(), pose.rightHandRoll(), entityPos, bodyYawRadians);
        setTrackedPart(model.rightSleeve, pose.rightHandPosition(), pose.rightHandYaw(),
                pose.rightHandPitch(), pose.rightHandRoll(), entityPos, bodyYawRadians);

        scale(model.head); scale(model.hat);
        scale(model.leftArm); scale(model.leftSleeve);
        scale(model.rightArm); scale(model.rightSleeve);

        // Save the original model state until the matching Post event.
        RenderStateStore.put(player, snapshot);
    }

    @SubscribeEvent
    public static void onPost(RenderPlayerEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        ModelSnapshot snapshot = RenderStateStore.remove(player);
        if (snapshot == null) return;
        snapshot.restore();
    }

    private static void setTrackedPart(ModelPart part, Vec3 worldPos,
                                       double yawRadians, double pitchRadians, double rollRadians,
                                       Vec3 entityPos, float bodyYawRadians) {
        // Convert the world-space tracking position into the player's body-local
        // model coordinates. Vivecraft's yaw/pitch/roll values are already radians.
        Vec3 local = worldPos.subtract(entityPos).yRot(bodyYawRadians);
        part.setPos((float) (local.x * 16.0), (float) (-local.y * 16.0), (float) (-local.z * 16.0));
        part.yRot = (float) (yawRadians - bodyYawRadians);
        part.xRot = (float) pitchRadians;
        part.zRot = (float) rollRadians;
    }

    private static void scale(ModelPart part) {
        part.xScale = SCALE;
        part.yScale = SCALE;
        part.zScale = SCALE;
    }

    /**
     * Render events are nested per player renderer call; keeping the snapshot
     * per entity avoids leaking modified model-part values into later renders.
     */
    private static final class RenderStateStore {
        private static final java.util.Map<AbstractClientPlayer, java.util.ArrayDeque<ModelSnapshot>> STATES =
                new java.util.WeakHashMap<>();

        static void put(AbstractClientPlayer player, ModelSnapshot state) {
            STATES.computeIfAbsent(player, ignored -> new java.util.ArrayDeque<>()).push(state);
        }

        static ModelSnapshot remove(AbstractClientPlayer player) {
            java.util.ArrayDeque<ModelSnapshot> stack = STATES.get(player);
            if (stack == null || stack.isEmpty()) return null;
            ModelSnapshot state = stack.pop();
            if (stack.isEmpty()) STATES.remove(player);
            return state;
        }
    }

    private static final class ModelSnapshot {
        private final ModelPart[] parts;
        private final PartState[] states;

        private ModelSnapshot(PlayerModel<?> model) {
            parts = new ModelPart[]{model.head, model.hat, model.body, model.leftArm, model.rightArm,
                    model.leftLeg, model.rightLeg, model.jacket, model.leftPants, model.rightPants,
                    model.leftSleeve, model.rightSleeve};
            states = new PartState[parts.length];
            for (int i = 0; i < parts.length; i++) states[i] = new PartState(parts[i]);
        }

        private void restore() {
            for (int i = 0; i < parts.length; i++) states[i].restore(parts[i]);
        }
    }

    private static final class PartState {
        private final boolean visible;
        private final float x, y, z, xRot, yRot, zRot, xScale, yScale, zScale;

        private PartState(ModelPart part) {
            visible = part.visible;
            x = part.x; y = part.y; z = part.z;
            xRot = part.xRot; yRot = part.yRot; zRot = part.zRot;
            xScale = part.xScale; yScale = part.yScale; zScale = part.zScale;
        }

        private void restore(ModelPart part) {
            part.visible = visible;
            part.setPos(x, y, z);
            part.xRot = xRot; part.yRot = yRot; part.zRot = zRot;
            part.xScale = xScale; part.yScale = yScale; part.zScale = zScale;
        }
    }
}
