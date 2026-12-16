package com.greenshiftmc.facehud;

import com.greenshiftmc.facehud.mixin.GuiGraphicsExtractorAccessor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

public final class FaceHudRenderer {
    private static AvatarRenderState cachedAvatarState;
    private static LocalPlayer lastPlayer;
    private static long lastExtractNanos = 0L;
    private static int lastConfigVersion = -1;

    private FaceHudRenderer() {}

    public static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!FaceHudConfig.get().enabled) {
            return;
        }
        if ((System.nanoTime() - FaceHudConfigScreen.lastRenderedNanos) < 250_000_000L) {
            return;
        }
        renderPortrait(graphics, deltaTracker.getGameTimeDeltaPartialTick(false), false);
    }

    public static void renderPortrait(GuiGraphicsExtractor graphics, float partialTick, boolean forceRefresh) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            cachedAvatarState = null;
            lastPlayer = null;
            return;
        }

        FaceHudConfig cfg = FaceHudConfig.get();
        int boxSize = cfg.size;
        int availW = Math.max(0, graphics.guiWidth() - boxSize);
        int availH = Math.max(0, graphics.guiHeight() - boxSize);
        int x0 = Math.round(availW * (cfg.posXPercent / 100.0F));
        int y0 = Math.round(availH * (cfg.posYPercent / 100.0F));
        int x1 = x0 + boxSize;
        int y1 = y0 + boxSize;

        long now = System.nanoTime();
        long intervalNanos = cfg.maxFps <= 0 ? 0L : (1_000_000_000L / cfg.maxFps);

        boolean needsRefresh = forceRefresh
                || cachedAvatarState == null
                || lastPlayer != player
                || lastConfigVersion != cfg.version()
                || intervalNanos == 0L
                || (now - lastExtractNanos) >= intervalNanos;

        if (needsRefresh) {
            AvatarRenderState extracted = extractPlayerHeadState(mc, player, partialTick, cfg);
            if (extracted == null) {
                return;
            }
            cachedAvatarState = extracted;
            lastPlayer = player;
            lastExtractNanos = now;
            lastConfigVersion = cfg.version();
        }

        float pipScale = cfg.mode3d ? (boxSize * 1.12F) : (boxSize * 1.32F);
        FaceHudRenderState pipState = new FaceHudRenderState(
                cachedAvatarState,
                cfg.mode3d,
                (float) cfg.yaw3d,
                (float) cfg.pitch3d,
                x0,
                y0,
                x1,
                y1,
                pipScale,
                !needsRefresh,
                cfg.version(),
                null
        );

        ((GuiGraphicsExtractorAccessor) (Object) graphics)
                .facehud$getGuiRenderState()
                .addPicturesInPictureState(pipState);
    }

    private static AvatarRenderState extractPlayerHeadState(
            Minecraft mc,
            LocalPlayer player,
            float partialTick,
            FaceHudConfig cfg
    ) {
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        EntityRenderState rawState;
        FaceHudContext.beginPortraitRender();
        FaceHudContext.enterExternalGuiDoll();
        boolean prevSpatialExtract = FaceHudContext.enterSpatialGuiExtract();
        try {
            rawState = dispatcher.extractEntity(player, partialTick);
        } finally {
            FaceHudContext.leaveSpatialGuiExtract(prevSpatialExtract);
            FaceHudContext.leaveExternalGuiDoll();
            FaceHudContext.endPortraitRender();
        }

        if (!(rawState instanceof AvatarRenderState state)) {
            return null;
        }

        state.bodyRot = 180.0F;
        state.yRot = 0.0F;
        state.xRot = 0.0F;
        state.lightCoords = 0x00F000F0;
        state.isInvisibleToPlayer = false;

        state.walkAnimationPos = 0.0F;
        state.walkAnimationSpeed = 0.0F;
        state.speedValue = 1.0F;
        state.pose = Pose.STANDING;
        state.isInWater = false;
        state.isAutoSpinAttack = false;

        state.isCrouching = false;
        state.isFallFlying = false;
        state.isVisuallySwimming = false;
        state.swimAmount = 0.0F;
        state.isPassenger = false;
        state.isUsingItem = false;
        state.shouldApplyFlyingYRot = false;
        state.flyingYRot = 0.0F;
        state.fallFlyingTimeInTicks = 0.0F;
        state.isSpectator = false;

        state.showHat = cfg.showHat;
        state.showJacket = false;
        state.showLeftPants = false;
        state.showRightPants = false;
        state.showLeftSleeve = false;
        state.showRightSleeve = false;
        state.showCape = false;
        state.arrowCount = 0;
        state.stingerCount = 0;
        state.parrotOnLeftShoulder = null;
        state.parrotOnRightShoulder = null;

        state.chestEquipment = ItemStack.EMPTY;
        state.legsEquipment = ItemStack.EMPTY;
        state.feetEquipment = ItemStack.EMPTY;

        if (cfg.hideArmor) {
            state.headEquipment = ItemStack.EMPTY;
            state.wornHeadType = null;
            state.wornHeadProfile = null;
        }

        FaceHudContext.markPortrait(state);
        return state;
    }
}