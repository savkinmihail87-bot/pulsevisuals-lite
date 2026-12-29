package com.example.pulsevisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VisualConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("pulsevisuals.json");

    public boolean hudEnabled = true;
    public boolean showWatermark = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean targetRing = true;
    public boolean chinaHat = true;
    public boolean jumpCircles = true;
    public int accentColor = 0xFF7C5CFF; // фиолетовый неон по умолчанию

    public static VisualConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                return GSON.fromJson(Files.readString(CONFIG_PATH), VisualConfig.class);
            } catch (IOException ignored) {}
        }
        VisualConfig cfg = new VisualConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {}
    }
}
