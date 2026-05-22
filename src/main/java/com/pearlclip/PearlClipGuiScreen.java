package com.pearlclip;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class PearlClipGuiScreen extends Screen {

    private static final int PANEL_W = 250;
    private static final int PANEL_H = 288;
    private static final int BTN_W = 214;
    private static final int BTN_H = 20;
    private static final int GAP = 24;

    private KeyBinding listeningFor = null;
    private ButtonWidget clipKeyButton;
    private ButtonWidget guiKeyButton;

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

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.enabled)
                .build(bx, row, BTN_W, BTN_H, Text.literal("Clip Assist"),
                        (btn, val) -> { cfg.enabled = val; cfg.save(); }));
        row += GAP;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.hudEnabled)
                .build(bx, row, BTN_W, BTN_H, Text.literal("HUD Indicator"),
                        (btn, val) -> { cfg.hudEnabled = val; cfg.save(); }));
        row += GAP;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.humanNoise)
                .build(bx, row, BTN_W, BTN_H, Text.literal("Human Noise"),
                        (btn, val) -> { cfg.humanNoise = val; cfg.save(); }));
        row += GAP;

        addDrawableChild(CyclingButtonWidget.<String>builder(s -> Text.literal(s))
                .values("HOLD", "TOGGLE")
                .initially(cfg.holdMode ? "HOLD" : "TOGGLE")
                .build(bx, row, BTN_W, BTN_H, Text.literal("Activation Mode"),
                        (btn, val) -> {
                            cfg.holdMode = "HOLD".equals(val);
                            if (!cfg.holdMode) PearlClipMod.TOGGLE_ACTIVE = false;
                            cfg.save();
                        }));
        row += GAP;

        final int rowWall = row;
        addDrawableChild(new SliderWidget(bx, rowWall, BTN_W, BTN_H,
                Text.literal("Max Wall Thickness: " + cfg.maxWallThickness),
                (cfg.maxWallThickness - 1) / 2.0) {
            @Override protected void updateMessage() {
                setMessage(Text.literal("Max Wall Thickness: " + ((int) Math.round(value * 2) + 1)));
            }
            @Override protected void applyValue() {
                cfg.maxWallThickness = (int) Math.round(value * 2) + 1; cfg.save();
            }
        });
        row += GAP;

        final int rowScan = row;
        addDrawableChild(new SliderWidget(bx, rowScan, BTN_W, BTN_H,
                Text.literal("Scan Distance: " + cfg.scanDistance + " blocks"),
                (cfg.scanDistance - 2) / 8.0) {
            @Override protected void updateMessage() {
                setMessage(Text.literal("Scan Distance: " + ((int) Math.round(value * 8) + 2) + " blocks"));
            }
            @Override protected void applyValue() {
                cfg.scanDistance = (int) Math.round(value * 8) + 2; cfg.save();
            }
        });
        row += GAP + 6;

        clipKeyButton = ButtonWidget.builder(
                Text.literal("Clip Key: [" + getKeyName(cfg.clipKeyCode) + "]"),
                btn -> startListening(PearlClipMod.clipKey))
                .dimensions(bx, row, BTN_W, BTN_H).build();
        addDrawableChild(clipKeyButton);
        row += GAP;

        guiKeyButton = ButtonWidget.builder(
                Text.literal("GUI Key: [" + getKeyName(cfg.guiKeyCode) + "]"),
                btn -> startListening(PearlClipMod.guiKey))
                .dimensions(bx, row, BTN_W, BTN_H).build();
        addDrawableChild(guiKeyButton);
        row += GAP + 4;

        int halfW = (BTN_W - 4) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("History"),
                btn -> this.client.setScreen(new ClipHistoryScreen(this)))
                .dimensions(bx, row, halfW, BTN_H).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> close())
                .dimensions(bx + halfW + 4, row, halfW, BTN_H).build());
    }

    private void startListening(KeyBinding binding) {
        listeningFor = binding;
        if (binding == PearlClipMod.clipKey)
            clipKeyButton.setMessage(Text.literal("§ePress a key... (ESC = unbind)"));
        else
            guiKeyButton.setMessage(Text.literal("§ePress a key... (ESC = unbind)"));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningFor != null) {
            InputUtil.Key newKey = (keyCode == GLFW.GLFW_KEY_ESCAPE)
                    ? InputUtil.UNKNOWN_KEY
                    : InputUtil.Type.KEYSYM.createFromCode(keyCode);
            applyKeybind(newKey);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applyKeybind(InputUtil.Key newKey) {
        PearlClipConfig cfg = PearlClipMod.CONFIG;
        listeningFor.setBoundKey(newKey);
        int code = newKey.getCode();

        if (listeningFor == PearlClipMod.clipKey) {
            cfg.clipKeyCode = code;
            clipKeyButton.setMessage(Text.literal("Clip Key: [" + getKeyName(code) + "]"));
        } else {
            cfg.guiKeyCode = code;
            guiKeyButton.setMessage(Text.literal("GUI Key: [" + getKeyName(code) + "]"));
        }

        KeyBinding.updateKeysByCode();
        cfg.save();
        listeningFor = null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xD0101020);

        int border = 0xFF4A90D9;
        ctx.fill(px,              py,              px + PANEL_W, py + 1,           border);
        ctx.fill(px,              py + PANEL_H-1,  px + PANEL_W, py + PANEL_H,     border);
        ctx.fill(px,              py,              px + 1,       py + PANEL_H,     border);
        ctx.fill(px + PANEL_W-1,  py,              px + PANEL_W, py + PANEL_H,     border);

        ctx.drawCenteredTextWithShadow(textRenderer,
                "§b§lPearl Clip", this.width / 2, py + 9, 0xFFFFFF);

        int sepY = py + 174;
        ctx.fill(px + 12, sepY, px + PANEL_W - 12, sepY + 1, 0x664A90D9);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7KEYBINDS",
                this.width / 2, sepY - 7, 0xAAAAAA);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            PearlClipConfig cfg = PearlClipMod.CONFIG;
            ClipResult result = PearlClipCalculator.findClipTarget(client.player);
            String modeLine = cfg.holdMode
                    ? "§7Hold §f[" + getKeyName(cfg.clipKeyCode) + "]§7 to clip"
                    : (PearlClipMod.TOGGLE_ACTIVE ? "§aToggle: ACTIVE" : "§cToggle: INACTIVE");
            String statusLine = result != null
                    ? "§aClip ready §7(" + result.wallThickness + "w)"
                    : "§cNo clip target nearby";
            ctx.drawCenteredTextWithShadow(textRenderer, modeLine,
                    this.width / 2, py + PANEL_H - 22, 0xFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, statusLine,
                    this.width / 2, py + PANEL_H - 11, 0xFFFFFF);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }

    private static String getKeyName(int code) {
        if (code == InputUtil.UNKNOWN_KEY.getCode()) return "NONE";
        try {
            return InputUtil.Type.KEYSYM.createFromCode(code)
                    .getLocalizedText().getString();
        } catch (Exception e) {
            return "?";
        }
    }
}
