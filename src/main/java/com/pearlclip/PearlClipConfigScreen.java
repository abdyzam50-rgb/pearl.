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

        general.addEntry(eb.startBooleanToggle(Text.literal("Clip Assist Enabled"), config.enabled)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Master on/off switch for the pearl clip assist."))
                .setSaveConsumer(v -> config.enabled = v)
                .build());

        general.addEntry(eb.startBooleanToggle(Text.literal("HUD Indicator"), config.hudEnabled)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Show the CLIP / NO CLIP indicator above your crosshair."))
                .setSaveConsumer(v -> config.hudEnabled = v)
                .build());

        general.addEntry(eb.startBooleanToggle(Text.literal("Human Noise"), config.humanNoise)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Adds small random variation to the aim angle so it looks like a human aiming rather than a machine."))
                .setSaveConsumer(v -> config.humanNoise = v)
                .build());

        general.addEntry(eb.startBooleanToggle(Text.literal("Hold Mode (off = Toggle)"), config.holdMode)
                .setDefaultValue(true)
                .setTooltip(Text.literal("ON: Hold the clip key to aim-assist. OFF: Press the clip key once to toggle assist on/off permanently."))
                .setSaveConsumer(v -> {
                    config.holdMode = v;
                    if (!v) PearlClipMod.TOGGLE_ACTIVE = false;
                })
                .build());

        general.addEntry(eb.startIntSlider(Text.literal("Max Wall Thickness"), config.maxWallThickness, 1, 3)
                .setDefaultValue(3)
                .setTooltip(Text.literal("Maximum solid-block thickness to attempt clipping through."))
                .setSaveConsumer(v -> config.maxWallThickness = v)
                .build());

        general.addEntry(eb.startIntSlider(Text.literal("Scan Distance"), config.scanDistance, 2, 10)
                .setDefaultValue(6)
                .setTooltip(Text.literal("How far ahead (in blocks) to look for clip targets."))
                .setSaveConsumer(v -> config.scanDistance = v)
                .build());

        return builder.build();
    }
}
