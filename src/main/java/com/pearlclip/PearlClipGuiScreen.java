package com.pearlclip;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class PearlClipGuiScreen extends Screen {

    private static final int PANEL_W = 244;
    private static final int PANEL_H = 230;
    private static final int BTN_W = 210;
    private static final int BTN_H = 20;

    public PearlClipGuiScreen() {
        super(Text.literal("Pearl Clip"));
    }

    @Override
    protected void init() {
        PearlClipConfig cfg = PearlClipMod.CONFIG;
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;
        int bx = px + (PANEL_W - BTN_W) / 2;
        int row = py + 28;
        int gap = 24;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.enabled)
                .build(bx, row, BTN_W, BTN_H, Text.literal("Clip Assist"),
                        (btn, val) -> { cfg.enabled = val; cfg.save(); }));
        row += gap;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.hudEnabled)
                .build(bx, row, BTN_W, BTN_H, Text.literal("HUD Indicator"),
                        (btn, val) -> { cfg.hudEnabled = val; cfg.save(); }));
        row += gap;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.humanNoise)
                .build(bx, row, BTN_W, BTN_H, Text.literal("Human Noise"),
                        (btn, val) -> { cfg.humanNoise = val; cfg.save(); }));
        row += gap;

        addDrawableChild(CyclingButtonWidget.<String>builder(s -> Text.literal(s))
                .values("HOLD", "TOGGLE")
                .initially(cfg.holdMode ? "HOLD" : "TOGGLE")
                .build(bx, row, BTN_W, BTN_H, Text.literal("Activation Mode"),
                        (btn, val) -> {
                            cfg.holdMode = "HOLD".equals(val);
                            if (!cfg.holdMode) PearlClipMod.TOGGLE_ACTIVE = false;
                            cfg.save();
                        }));
        row += gap;

        final int rowForWall = row;
        addDrawableChild(new SliderWidget(bx, rowForWall, BTN_W, BTN_H,
                Text.literal("Max Wall Thickness: " + cfg.maxWallThickness),
                (cfg.maxWallThickness - 1) / 2.0) {
            @Override
            protected void updateMessage() {
                int v = (int) Math.round(this.value * 2) + 1;
                setMessage(Text.literal("Max Wall Thickness: " + v));
            }
            @Override
            protected void applyValue() {
                cfg.maxWallThickness = (int) Math.round(this.value * 2) + 1;
                cfg.save();
            }
        });
        row += gap;

        final int rowForScan = row;
        addDrawableChild(new SliderWidget(bx, rowForScan, BTN_W, BTN_H,
                Text.literal("Scan Distance: " + cfg.scanDistance + " blocks"),
                (cfg.scanDistance - 2) / 8.0) {
            @Override
            protected void updateMessage() {
                int v = (int) Math.round(this.value * 8) + 2;
                setMessage(Text.literal("Scan Distance: " + v + " blocks"));
            }
            @Override
            protected void applyValue() {
                cfg.scanDistance = (int) Math.round(this.value * 8) + 2;
                cfg.save();
            }
        });
        row += gap + 4;

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> this.close())
                .dimensions(bx, row, BTN_W, BTN_H)
                .build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xD0101020);

        int border = 0xFF4A90D9;
        ctx.fill(px,                  py,                  px + PANEL_W, py + 1,           border);
        ctx.fill(px,                  py + PANEL_H - 1,    px + PANEL_W, py + PANEL_H,     border);
        ctx.fill(px,                  py,                  px + 1,       py + PANEL_H,     border);
        ctx.fill(px + PANEL_W - 1,   py,                  px + PANEL_W, py + PANEL_H,     border);

        ctx.drawCenteredTextWithShadow(textRenderer,
                "§b§lPearl Clip", this.width / 2, py + 9, 0xFFFFFF);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            ClipResult result = PearlClipCalculator.findClipTarget(client.player);
            String modeLabel = PearlClipMod.CONFIG.holdMode
                    ? "§7[HOLD §fG§7 to clip]"
                    : (PearlClipMod.TOGGLE_ACTIVE ? "§a[TOGGLE ON]" : "§c[TOGGLE OFF]");
            String statusLine = result != null
                    ? "§aClip ready §7(" + result.wallThickness + "w)"
                    : "§cNo clip target";
            ctx.drawCenteredTextWithShadow(textRenderer, modeLabel,
                    this.width / 2, py + PANEL_H - 20, 0xFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, statusLine,
                    this.width / 2, py + PANEL_H - 10, 0xFFFFFF);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
