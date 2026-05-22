package com.pearlclip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.List;

public class PearlPreviewRenderer {

    private static final int DASH_ON = 2;
    private static final int DASH_TOTAL = 4;
    private static final int RING_SEGMENTS = 24;

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(PearlPreviewRenderer::render);
    }

    private static void render(WorldRenderContext ctx) {
        if (!PearlClipMod.isClipActive()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ClipResult clip = PearlClipCalculator.findClipTarget(client.player);
        if (clip == null) return;

        PearlTrajectory.SimResult sim = PearlTrajectory.simulate(
                client.player, clip.yaw, clip.pitch);

        List<Vec3d> points = sim.points();
        Vec3d landing = sim.landingPos();

        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        Matrix4f mat = matrices.peek().getPositionMatrix();

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(2.0f);

        drawTrajectory(mat, cam, points);
        drawLandingRing(mat, cam, landing);

        RenderSystem.lineWidth(1.0f);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void drawTrajectory(Matrix4f mat, Vec3d cam, List<Vec3d> points) {
        if (points.size() < 2) return;

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < points.size() - 1; i++) {
            if (i % DASH_TOTAL >= DASH_ON) continue;

            Vec3d p1 = points.get(i).subtract(cam);
            Vec3d p2 = points.get(i + 1).subtract(cam);

            float alpha = 0.85f - (i / (float) points.size()) * 0.4f;
            int a = (int) (alpha * 255);

            buf.vertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).color(30, 255, 130, a);
            buf.vertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).color(30, 255, 130, a);
        }

        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void drawLandingRing(Matrix4f mat, Vec3d cam, Vec3d landing) {
        float pulse = (float) (Math.sin(System.currentTimeMillis() * 0.006) * 0.12 + 0.42);

        Vec3d rel = landing.subtract(cam);
        float rx = (float) rel.x;
        float ry = (float) rel.y + 0.03f;
        float rz = (float) rel.z;

        Tessellator tess = Tessellator.getInstance();

        for (int ring = 0; ring < 2; ring++) {
            float radius = pulse + ring * 0.14f;
            int alpha = ring == 0 ? 220 : 120;

            BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

            for (int s = 0; s < RING_SEGMENTS; s++) {
                float a1 = (float) (s * 2 * Math.PI / RING_SEGMENTS);
                float a2 = (float) ((s + 1) * 2 * Math.PI / RING_SEGMENTS);

                buf.vertex(mat,
                    rx + (float) Math.cos(a1) * radius,
                    ry,
                    rz + (float) Math.sin(a1) * radius).color(30, 255, 130, alpha);
                buf.vertex(mat,
                    rx + (float) Math.cos(a2) * radius,
                    ry,
                    rz + (float) Math.sin(a2) * radius).color(30, 255, 130, alpha);
            }

            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        Tessellator tess2 = Tessellator.getInstance();
        BufferBuilder cross = tess2.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        float cs = 0.08f;
        cross.vertex(mat, rx - cs, ry, rz).color(30, 255, 130, 180);
        cross.vertex(mat, rx + cs, ry, rz).color(30, 255, 130, 180);
        cross.vertex(mat, rx, ry, rz - cs).color(30, 255, 130, 180);
        cross.vertex(mat, rx, ry, rz + cs).color(30, 255, 130, 180);
        BufferRenderer.drawWithGlobalProgram(cross.end());
    }
}
