package com.pearlclip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class PearlClipMod implements ClientModInitializer {

    public static final String MOD_ID = "pearlclip";

    public static KeyBinding clipKey;
    public static KeyBinding guiKey;
    public static PearlClipConfig CONFIG;

    public static boolean TOGGLE_ACTIVE = false;

    @Override
    public void onInitializeClient() {
        CONFIG = PearlClipConfig.load();

        clipKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pearlclip.activate",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.pearlclip.main"
        ));

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pearlclip.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_CONTROL,
                "category.pearlclip.main"
        ));

        clipKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(CONFIG.clipKeyCode));
        guiKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(CONFIG.guiKeyCode));
        KeyBinding.updateKeysByCode();

        HudRenderCallback.EVENT.register(new PearlClipHud());
        PearlPreviewRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (guiKey.wasPressed()) {
                client.setScreen(new PearlClipGuiScreen());
            }

            if (!CONFIG.holdMode) {
                while (clipKey.wasPressed()) {
                    TOGGLE_ACTIVE = !TOGGLE_ACTIVE;
                }
            }
        });
    }

    public static boolean isClipActive() {
        if (CONFIG == null || !CONFIG.enabled) return false;
        if (CONFIG.holdMode) {
            return clipKey.isPressed();
        } else {
            return TOGGLE_ACTIVE;
        }
    }
}
