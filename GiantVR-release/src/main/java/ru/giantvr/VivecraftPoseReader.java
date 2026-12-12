package ru.giantvr;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.vivecraft.api.VRAPI;
import org.vivecraft.api.data.VRPose;
import org.vivecraft.api.data.VRBodyPartData;

import javax.annotation.Nullable;

/**
 * Reads the latest server-known Vivecraft pose. Vivecraft transmits these
 * poses to the server, so the same data is available when rendering remote
 * VR players on clients (provided the server also runs Vivecraft).
 */
public final class VivecraftPoseReader {
    private VivecraftPoseReader() {}

    @Nullable
    public static TrackedPose read(Player player) {
        VRAPI api = VRAPI.instance();
        if (api == null || !api.isVRPlayer(player)) return null;

        VRPose pose = api.getVRPose(player);
        if (pose == null) return null;

        VRBodyPartData head = pose.getHead();
        // MAIN_HAND means the player's dominant hand; it is not always right.
        VRBodyPartData left = pose.isLeftHanded()
                ? pose.getMainHand() : pose.getOffHand();
        VRBodyPartData right = pose.isLeftHanded()
                ? pose.getOffHand() : pose.getMainHand();

        if (head == null || left == null || right == null) return null;

        return new TrackedPose(
                head.getPos(), head.getYaw(), head.getPitch(), head.getRoll(),
                left.getPos(), left.getYaw(), left.getPitch(), left.getRoll(),
                right.getPos(), right.getYaw(), right.getPitch(), right.getRoll()
        );
    }

    /** Vivecraft API angles are radians; positions are world-space Minecraft coordinates. */
    public record TrackedPose(
            Vec3 headPosition, double headYaw, double headPitch, double headRoll,
            Vec3 leftHandPosition, double leftHandYaw, double leftHandPitch, double leftHandRoll,
            Vec3 rightHandPosition, double rightHandYaw, double rightHandPitch, double rightHandRoll
    ) {}
}
