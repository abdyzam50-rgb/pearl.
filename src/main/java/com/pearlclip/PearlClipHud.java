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

        PearlClipConfig config = PearlClipMod.CONFIG;
        if (config != null && !config.hudEnabled) return;

        if (!PearlClipMod.clipKey.isPressed()) return;

        ClipResult result = PearlClipCalculator.findClipTarget(client.player);

        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;

        String label;
        int color;

        if (result != null) {
            label = "CLIP [" + result.wallThickness + "w]";
            color = 0x00FF00;
        } else {
            label = "NO CLIP";
            color = 0xFF4444;
        }

        int textW = client.textRenderer.getWidth(label);
        drawContext.fill(cx - textW / 2 - 3, cy + 6, cx + textW / 2 + 3, cy + 17, 0x88000000);
        drawContext.drawCenteredTextWithShadow(client.textRenderer, label, cx, cy + 7, color);
    }
}
