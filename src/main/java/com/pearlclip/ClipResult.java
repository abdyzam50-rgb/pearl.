package com.pearlclip;

import net.minecraft.util.math.Vec3d;

public class ClipResult {
    public final float yaw;
    public final float pitch;
    public final Vec3d targetPos;
    public final int wallThickness;

    public ClipResult(float yaw, float pitch, Vec3d targetPos, int wallThickness) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.targetPos = targetPos;
        this.wallThickness = wallThickness;
    }
}
