package com.pearlclip;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class PearlClipHud implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        if (client.options.debugEnabled) return;

        boolean active = PearlClipMod.clipKey.isPressed();
        if (!active) return;

        ClipResult result = PearlClipCalculator.findClipTarget(client.player);

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int cx = screenW / 2;
        int cy = screenH / 2;

        if (result != null) {
            String label = "CLIP [" + result.wallThickness + "w]";
            int textW = client.textRenderer.getWidth(label);
            drawContext.fill(cx - textW / 2 - 3, cy + 6, cx + textW / 2 + 3, cy + 17, 0x88000000);
            drawContext.drawCenteredTextWithShadow(client.textRenderer, label, cx, cy + 7, 0x00FF00);
        } else {
            String label = "NO CLIP";
            int textW = client.textRenderer.getWidth(label);
            drawContext.fill(cx - textW / 2 - 3, cy + 6, cx + textW / 2 + 3, cy + 17, 0x88000000);
            drawContext.drawCenteredTextWithShadow(client.textRenderer, label, cx, cy + 7, 0xFF4444);
        }
    }
}
