package com.pearlclip;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class PearlTrajectory {

    private static final int MAX_TICKS = 80;
    private static final double GRAVITY = 0.03;
    private static final double DRAG = 0.99;
    private static final double THROW_SPEED = 1.5;

    public record SimResult(List<Vec3d> points, Vec3d landingPos, boolean hitBlock) {}

    public static SimResult simulate(ClientPlayerEntity player, float yaw, float pitch) {
        World world = player.getWorld();

        double radYaw = Math.toRadians(yaw);
        double radPitch = Math.toRadians(pitch);
        double cosPitch = Math.cos(radPitch);

        double vx = -Math.sin(radYaw) * cosPitch * THROW_SPEED;
        double vy = -Math.sin(radPitch) * THROW_SPEED;
        double vz =  Math.cos(radYaw) * cosPitch * THROW_SPEED;

        Vec3d pos = player.getEyePos().add(
            -Math.sin(radYaw) * cosPitch * 0.15,
            -Math.sin(radPitch) * 0.15,
             Math.cos(radYaw) * cosPitch * 0.15
        );

        List<Vec3d> points = new ArrayList<>();
        points.add(pos);
        Vec3d landing = pos;
        boolean hitBlock = false;

        for (int t = 0; t < MAX_TICKS; t++) {
            vy -= GRAVITY;
            vx *= DRAG;
            vy *= DRAG;
            vz *= DRAG;

            Vec3d next = pos.add(vx, vy, vz);

            BlockHitResult hit = world.raycastBlock(
                new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    player)
            );

            if (hit.getType() != HitResult.Type.MISS) {
                landing = hit.getPos();
                points.add(landing);
                hitBlock = true;
                break;
            }

            pos = next;
            points.add(pos);
            landing = pos;
        }

        return new SimResult(points, landing, hitBlock);
    }
}
