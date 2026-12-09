package com.greenshiftmc.facehud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class FaceHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("facehud.json");
    private static FaceHudConfig instance = new FaceHudConfig();

    public boolean enabled = true;
    public boolean mode3d = false;
    public boolean hideArmor = true;
    public boolean showHat = true;
    public int posXPercent = 3;
    public int posYPercent = 4;
    public int size = 56;
    public int yaw3d = -22;
    public int pitch3d = -8;
    public int maxFps = 30;

    private transient int version = 1;

    public static FaceHudConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                FaceHudConfig loaded = GSON.fromJson(json, FaceHudConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    loaded.version = instance.version + 1;
                    instance = loaded;
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        save();
    }

    public static void save() {
        instance.clamp();
        instance.bumpVersion();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException ignored) {
        }
    }

    public void resetDefaults() {
        this.enabled = true;
        this.mode3d = false;
        this.hideArmor = true;
        this.showHat = true;
        this.posXPercent = 3;
        this.posYPercent = 4;
        this.size = 56;
        this.yaw3d = -22;
        this.pitch3d = -8;
        this.maxFps = 30;
        bumpVersion();
    }

    public void clamp() {
        this.posXPercent = Math.max(0, Math.min(100, this.posXPercent));
        this.posYPercent = Math.max(0, Math.min(100, this.posYPercent));
        this.size = Math.max(24, Math.min(160, this.size));
        this.yaw3d = Math.max(-60, Math.min(60, this.yaw3d));
        this.pitch3d = Math.max(-35, Math.min(35, this.pitch3d));
        if (this.maxFps != 0 && this.maxFps != 15 && this.maxFps != 20 && this.maxFps != 30 && this.maxFps != 60) {
            this.maxFps = 30;
        }
    }

    public void bumpVersion() {
        this.version++;
    }

    public int version() {
        return this.version;
    }
}