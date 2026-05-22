package com.pearlclip;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class PearlClipConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pearlclip.json");

    public boolean enabled = true;
    public boolean hudEnabled = true;
    public boolean humanNoise = true;
    public boolean holdMode = true;
    public int maxWallThickness = 3;
    public int scanDistance = 6;

    public int clipKeyCode = GLFW.GLFW_KEY_G;
    public int guiKeyCode = GLFW.GLFW_KEY_RIGHT_CONTROL;

    public static PearlClipConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                PearlClipConfig loaded = GSON.fromJson(reader, PearlClipConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    return loaded;
                }
            } catch (IOException e) {
                System.err.println("[PearlClip] Failed to load config, using defaults: " + e.getMessage());
            }
        }
        PearlClipConfig defaults = new PearlClipConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            System.err.println("[PearlClip] Failed to save config: " + e.getMessage());
        }
    }

    private void clamp() {
        maxWallThickness = Math.max(1, Math.min(3, maxWallThickness));
        scanDistance = Math.max(2, Math.min(10, scanDistance));
    }
}
