package com.pearlclip;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ClipHistoryScreen extends Screen {

    private static final int PANEL_W = 280;
    private static final int ROW_H = 22;
    private static final int HEADER_H = 30;
    private static final int FOOTER_H = 32;

    private final Screen parent;

    public ClipHistoryScreen(Screen parent) {
        super(Text.literal("Clip History"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<ClipHistory.ClipEntry> entries = ClipHistory.getEntries();
        int panelH = HEADER_H + Math.max(entries.size(), 1) * ROW_H + FOOTER_H + 8;
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - panelH) / 2;
        int bx = px + (PANEL_W - 180) / 2;
        int btnY = py + panelH - FOOTER_H + 6;

        addDrawableChild(ButtonWidget.builder(Text.literal("Clear History"),
                btn -> { ClipHistory.clear(); this.init(); })
                .dimensions(bx - 4, btnY, 84, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"),
                btn -> this.client.setScreen(parent))
                .dimensions(bx + 84 + 8, btnY, 84, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        List<ClipHistory.ClipEntry> entries = ClipHistory.getEntries();
        int panelH = HEADER_H + Math.max(entries.size(), 1) * ROW_H + FOOTER_H + 8;
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - panelH) / 2;

        ctx.fill(px, py, px + PANEL_W, py + panelH, 0xD0101020);
        int border = 0xFF4A90D9;
        ctx.fill(px,              py,              px + PANEL_W, py + 1,          border);
        ctx.fill(px,              py + panelH - 1, px + PANEL_W, py + panelH,     border);
        ctx.fill(px,              py,              px + 1,       py + panelH,     border);
        ctx.fill(px + PANEL_W-1,  py,              px + PANEL_W, py + panelH,     border);

        ctx.drawCenteredTextWithShadow(textRenderer,
                "§b§lClip History", this.width / 2, py + 9, 0xFFFFFF);

        ctx.fill(px + 8, py + HEADER_H - 1, px + PANEL_W - 8, py + HEADER_H, 0x554A90D9);

        if (entries.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "§7No clips recorded yet.", this.width / 2, py + HEADER_H + 6, 0xFFFFFF);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                ClipHistory.ClipEntry e = entries.get(i);
                int rowY = py + HEADER_H + 4 + i * ROW_H;

                if (i % 2 == 0) {
                    ctx.fill(px + 4, rowY - 2, px + PANEL_W - 4, rowY + ROW_H - 4, 0x221A3A6A);
                }

                String wallStr = "§7[§f" + e.wallThickness() + "w§7]";
                String posStr = "§f" + e.posString();
                String timeStr = "§8" + e.timeAgo();

                ctx.drawTextWithShadow(textRenderer, wallStr, px + 10, rowY, 0xFFFFFF);
                ctx.drawCenteredTextWithShadow(textRenderer, posStr, this.width / 2, rowY, 0xFFFFFF);
                int timeW = textRenderer.getWidth(timeStr);
                ctx.drawTextWithShadow(textRenderer, timeStr,
                        px + PANEL_W - timeW - 10, rowY, 0xFFFFFF);
            }
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.client.setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
