package com.pearlclip;

import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PearlClipCalculator {

    private static final int MAX_WALL_THICKNESS = 3;
    private static final double STEP = 0.08;
    private static final double SCAN_DISTANCE = 6.0;

    public static ClipResult findClipTarget(ClientPlayerEntity player) {
        World world = player.getWorld();
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVector().normalize();

        boolean inWall = false;
        int wallBlockCount = 0;
        BlockPos lastSolidPos = null;

        for (double d = 0.2; d <= SCAN_DISTANCE; d += STEP) {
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
                        if (wallBlockCount > MAX_WALL_THICKNESS) {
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
        BlockState belowState = world.getBlockState(below);

        if (isSolid(world, below, belowState)) {
            return Vec3d.ofCenter(exitBlock);
        }

        BlockPos twoBelow = exitBlock.down(2);
        BlockState twoBelowState = world.getBlockState(twoBelow);
        if (!isSolid(world, exitBlock.down(), world.getBlockState(exitBlock.down()))
                && isSolid(world, twoBelow, twoBelowState)) {
            return Vec3d.ofCenter(exitBlock.down());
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
