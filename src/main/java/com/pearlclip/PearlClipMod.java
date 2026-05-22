package com.pearlclip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class PearlClipMod implements ClientModInitializer {

    public static final String MOD_ID = "pearlclip";

    public static KeyBinding clipKey;
    public static PearlClipConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = PearlClipConfig.load();

        clipKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pearlclip.activate",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.pearlclip.main"
        ));

        HudRenderCallback.EVENT.register(new PearlClipHud());
    }
}
