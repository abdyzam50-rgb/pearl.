package com.pearlclip;

import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClipHistory {

    public static final int MAX_ENTRIES = 8;
    private static final List<ClipEntry> ENTRIES = new ArrayList<>();

    public record ClipEntry(long timeMs, Vec3d position, int wallThickness) {

        public String timeAgo() {
            long seconds = (System.currentTimeMillis() - timeMs) / 1000;
            if (seconds < 60) return seconds + "s ago";
            long minutes = seconds / 60;
            if (minutes < 60) return minutes + "m ago";
            return (minutes / 60) + "h ago";
        }

        public String posString() {
            return (int) position.x + ", " + (int) position.y + ", " + (int) position.z;
        }
    }

    public static void record(Vec3d pos, int wallThickness) {
        ENTRIES.add(0, new ClipEntry(System.currentTimeMillis(), pos, wallThickness));
        if (ENTRIES.size() > MAX_ENTRIES) {
            ENTRIES.remove(ENTRIES.size() - 1);
        }
    }

    public static List<ClipEntry> getEntries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static void clear() {
        ENTRIES.clear();
    }
}
