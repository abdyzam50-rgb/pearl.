package com.pearlclip;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PearlClipConfigScreen {

    public static Screen create(Screen parent) {
        PearlClipConfig config = PearlClipMod.CONFIG;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("Pearl Clip Settings"))
                .setSavingRunnable(config::save);

        ConfigEntryBuilder eb = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

        general.addEntry(eb.startBooleanToggle(
                        Text.literal("HUD Indicator"),
                        config.hudEnabled)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Show the CLIP / NO CLIP indicator above your crosshair while the clip key is held."))
                .setSaveConsumer(v -> config.hudEnabled = v)
                .build());

        general.addEntry(eb.startIntSlider(
                        Text.literal("Max Wall Thickness"),
                        config.maxWallThickness, 1, 3)
                .setDefaultValue(3)
                .setTooltip(Text.literal("Maximum number of solid blocks the pearl is allowed to clip through. Lower values are more conservative."))
                .setSaveConsumer(v -> config.maxWallThickness = v)
                .build());

        general.addEntry(eb.startIntSlider(
                        Text.literal("Scan Distance"),
                        config.scanDistance, 2, 10)
                .setDefaultValue(6)
                .setTooltip(Text.literal("How far ahead (in blocks) to scan for clip targets."))
                .setSaveConsumer(v -> config.scanDistance = v)
                .build());

        return builder.build();
    }
}
