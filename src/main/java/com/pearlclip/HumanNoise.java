package com.pearlclip;

import java.util.Random;

public class HumanNoise {

    private static final Random RANDOM = new Random();

    private static final float YAW_STDDEV = 0.55f;
    private static final float PITCH_STDDEV = 0.38f;

    private static final float MAX_YAW_OFFSET = 1.4f;
    private static final float MAX_PITCH_OFFSET = 0.9f;

    public static float applyYaw(float yaw) {
        if (PearlClipMod.CONFIG == null || !PearlClipMod.CONFIG.humanNoise) return yaw;
        float noise = (float) (RANDOM.nextGaussian() * YAW_STDDEV);
        noise = Math.max(-MAX_YAW_OFFSET, Math.min(MAX_YAW_OFFSET, noise));
        return yaw + noise;
    }

    public static float applyPitch(float pitch) {
        if (PearlClipMod.CONFIG == null || !PearlClipMod.CONFIG.humanNoise) return pitch;
        float noise = (float) (RANDOM.nextGaussian() * PITCH_STDDEV);
        noise = Math.max(-MAX_PITCH_OFFSET, Math.min(MAX_PITCH_OFFSET, noise));
        return pitch + noise;
    }
}
