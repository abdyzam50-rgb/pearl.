package com.pearlclip;

import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PearlClipCalculator {

    private static final double STEP = 0.08;

    public static ClipResult findClipTarget(ClientPlayerEntity player) {
        PearlClipConfig config = PearlClipMod.CONFIG;
        World world = player.getWorld();
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVector().normalize();

        int maxThickness = (config != null) ? config.maxWallThickness : 3;
        double maxDist = (config != null) ? config.scanDistance : 6.0;

        boolean inWall = false;
        int wallBlockCount = 0;
        BlockPos lastSolidPos = null;

        for (double d = 0.2; d <= maxDist; d += STEP) {
            Vec3d pos = eye.add(look.multiply(d));
            BlockPos bp = BlockPos.ofFloored(pos);
            BlockState state = world.getBlockState(bp);
            boolean solid = isSolid(world, bp, state);

            if (!inWall) {
                if (solid) {
                    inWall = true;
                    wallBlockCount = 1;
                    lastSolidPos = bp;
                }
            } else {
                if (solid) {
                    if (!bp.equals(lastSolidPos)) {
                        wallBlockCount++;
                        lastSolidPos = bp;
                        if (wallBlockCount > maxThickness) {
                            return null;
                        }
                    }
                } else {
                    if (wallBlockCount >= 1) {
                        Vec3d landTarget = findLandingSpot(world, bp);
                        if (landTarget != null) {
                            return buildResult(eye, landTarget, wallBlockCount);
                        }
                    }
                    return null;
                }
            }
        }

        return null;
    }

    private static Vec3d findLandingSpot(World world, BlockPos exitBlock) {
        BlockPos below = exitBlock.down();
        if (isSolid(world, below, world.getBlockState(below))) {
            return Vec3d.ofCenter(exitBlock);
        }
        BlockPos twoBelow = exitBlock.down(2);
        if (!isSolid(world, below, world.getBlockState(below))
                && isSolid(world, twoBelow, world.getBlockState(twoBelow))) {
            return Vec3d.ofCenter(below);
        }
        return Vec3d.ofCenter(exitBlock);
    }

    private static ClipResult buildResult(Vec3d eye, Vec3d target, int thickness) {
        Vec3d delta = target.subtract(eye);
        double horizDist = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizDist));
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        return new ClipResult(yaw, pitch, target, thickness);
    }

    private static boolean isSolid(World world, BlockPos pos, BlockState state) {
        return !state.isAir() && state.isSolidBlock(world, pos);
    }
}
