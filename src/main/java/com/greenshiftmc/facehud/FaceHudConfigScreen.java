package com.greenshiftmc.facehud;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FaceHudConfigScreen extends Screen {
    private static final int[] FPS_STEPS = {15, 20, 30, 60, 0};
    static volatile long lastRenderedNanos = 0L;

    private final Screen parent;

    public FaceHudConfigScreen(Screen parent) {
        super(Component.literal("FaceHUD Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        FaceHudConfig cfg = FaceHudConfig.get();
        int colW = 152;
        int gap = 8;
        int leftX = this.width / 2 - colW - gap / 2;
        int rightX = this.width / 2 + gap / 2;
        int y = 34;
        int rowH = 24;

        // Row 1: Enabled | Mode (2D/3D)
        addRenderableWidget(Button.builder(enabledLabel(cfg), btn -> {
            cfg.enabled = !cfg.enabled;
            cfg.bumpVersion();
            btn.setMessage(enabledLabel(cfg));
        }).bounds(leftX, y, colW, 20).build());

        addRenderableWidget(Button.builder(modeLabel(cfg), btn -> {
            cfg.mode3d = !cfg.mode3d;
            cfg.bumpVersion();
            btn.setMessage(modeLabel(cfg));
        }).bounds(rightX, y, colW, 20).build());
        y += rowH;

        // Row 2: Hide Armor | Show Hat Layer
        addRenderableWidget(Button.builder(hideArmorLabel(cfg), btn -> {
            cfg.hideArmor = !cfg.hideArmor;
            cfg.bumpVersion();
            btn.setMessage(hideArmorLabel(cfg));
        }).bounds(leftX, y, colW, 20).build());

        addRenderableWidget(Button.builder(showHatLabel(cfg), btn -> {
            cfg.showHat = !cfg.showHat;
            cfg.bumpVersion();
            btn.setMessage(showHatLabel(cfg));
        }).bounds(rightX, y, colW, 20).build());
        y += rowH;

        // Row 3: Position X | Position Y
        addRenderableWidget(new IntSlider(leftX, y, colW, 20, "Pos X", "%", 0, 100, cfg.posXPercent, val -> {
            cfg.posXPercent = val;
            cfg.bumpVersion();
        }));
        addRenderableWidget(new IntSlider(rightX, y, colW, 20, "Pos Y", "%", 0, 100, cfg.posYPercent, val -> {
            cfg.posYPercent = val;
            cfg.bumpVersion();
        }));
        y += rowH;

        // Row 4: Size | Refresh Rate
        addRenderableWidget(new IntSlider(leftX, y, colW, 20, "Size", "px", 24, 160, cfg.size, val -> {
            cfg.size = val;
            cfg.bumpVersion();
        }));
        addRenderableWidget(Button.builder(fpsLabel(cfg), btn -> {
            cfg.maxFps = nextFps(cfg.maxFps);
            cfg.bumpVersion();
            btn.setMessage(fpsLabel(cfg));
        }).bounds(rightX, y, colW, 20).build());
        y += rowH;

        // Row 5: 3D Yaw | 3D Pitch
        addRenderableWidget(new IntSlider(leftX, y, colW, 20, "3D Yaw", "\u00B0", -60, 60, cfg.yaw3d, val -> {
            cfg.yaw3d = val;
            cfg.bumpVersion();
        }));
        addRenderableWidget(new IntSlider(rightX, y, colW, 20, "3D Pitch", "\u00B0", -35, 35, cfg.pitch3d, val -> {
            cfg.pitch3d = val;
            cfg.bumpVersion();
        }));
        y += rowH + 10;

        // Row 6: Reset | Done
        addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), btn -> {
            cfg.resetDefaults();
            FaceHudConfig.save();
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen(new FaceHudConfigScreen(this.parent));
            }
        }).bounds(leftX, y, colW, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                .bounds(rightX, y, colW, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        lastRenderedNanos = System.nanoTime();
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
        if (this.minecraft != null && this.minecraft.player == null) {
            graphics.centeredText(this.font, "Join a world to see the live portrait preview", this.width / 2, this.height - 20, 0xFFAAAAAA);
        } else if (FaceHudConfig.get().enabled) {
            FaceHudRenderer.renderPortrait(graphics, partialTick, true);
        }
    }

    @Override
    public void onClose() {
        lastRenderedNanos = 0L;
        FaceHudConfig.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private static Component enabledLabel(FaceHudConfig cfg) {
        return Component.literal("HUD Portrait: " + (cfg.enabled ? "ON" : "OFF"));
    }

    private static Component modeLabel(FaceHudConfig cfg) {
        return Component.literal("Mode: " + (cfg.mode3d ? "3D (Angled)" : "2D (Flat)"));
    }

    private static Component hideArmorLabel(FaceHudConfig cfg) {
        return Component.literal("Hide Armor: " + (cfg.hideArmor ? "ON" : "OFF"));
    }

    private static Component showHatLabel(FaceHudConfig cfg) {
        return Component.literal("Hat Layer: " + (cfg.showHat ? "ON" : "OFF"));
    }

    private static Component fpsLabel(FaceHudConfig cfg) {
        return Component.literal("Refresh: " + (cfg.maxFps <= 0 ? "Unlimited" : (cfg.maxFps + " FPS")));
    }

    private static int nextFps(int current) {
        for (int i = 0; i < FPS_STEPS.length; i++) {
            if (FPS_STEPS[i] == current) {
                return FPS_STEPS[(i + 1) % FPS_STEPS.length];
            }
        }
        return 30;
    }

    private static final class IntSlider extends AbstractSliderButton {
        private final String label;
        private final String suffix;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int width, int height, String label, String suffix, int min, int max, int initial, IntConsumer onChange) {
            super(x, y, width, height, Component.empty(), (double) (initial - min) / (double) (max - min));
            this.label = label;
            this.suffix = suffix;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int currentValue() {
            return (int) Math.round(this.min + this.value * (this.max - this.min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(this.label + ": " + currentValue() + this.suffix));
        }

        @Override
        protected void applyValue() {
            this.onChange.accept(currentValue());
        }
    }
}