package com.greenshiftmc.facehud;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public final class FaceHudPipRenderer extends PictureInPictureRenderer<FaceHudRenderState> {
    private static final float HEAD_CENTER_Y = 1.6416F;

    private final EntityRenderDispatcher entityRenderDispatcher;
    private boolean hasRenderedOnce = false;
    private int lastConfigVersion = -1;

    public FaceHudPipRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super();
        this.entityRenderDispatcher = entityRenderDispatcher;
    }

    @Override
    public Class<FaceHudRenderState> getRenderStateClass() {
        return FaceHudRenderState.class;
    }

    @Override
    public void prepare(
            FaceHudRenderState state,
            GuiRenderState guiRenderState,
            FeatureRenderDispatcher featureRenderDispatcher,
            int guiScale
    ) {
        FaceHudContext.beginPortraitRender();
        boolean prevInGui = FaceHudContext.enterEtfEmfGui(state.avatarState());
        try {
            super.prepare(state, guiRenderState, featureRenderDispatcher, guiScale);
        } finally {
            FaceHudContext.restoreIsolatedModel();
            FaceHudContext.leaveEtfEmfGui(prevInGui);
            FaceHudContext.endPortraitRender();
        }
    }

    @Override
    protected boolean textureIsReadyToBlit(FaceHudRenderState state) {
        return this.hasRenderedOnce
                && state.useCachedTexture()
                && state.configVersion() == this.lastConfigVersion;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected void renderToTexture(FaceHudRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.lighting().setupFor(
                state.mode3d() ? Lighting.Entry.ENTITY_IN_UI : Lighting.Entry.ITEMS_FLAT
        );

        poseStack.pushPose();
        poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
        if (state.mode3d()) {
            poseStack.rotate(Axis.XP.rotationDegrees(state.pitchDegrees()));
            poseStack.rotate(Axis.YP.rotationDegrees(state.yawDegrees()));
        }
        poseStack.translate(0.0F, -HEAD_CENTER_Y, 0.0F);

        CameraRenderState cameraState = new CameraRenderState();
        FaceHudContext.enterExternalGuiDoll();
        try {
            this.entityRenderDispatcher.submit(
                    state.avatarState(),
                    cameraState,
                    0.0,
                    0.0,
                    0.0,
                    poseStack,
                    collector
            );
        } finally {
            FaceHudContext.leaveExternalGuiDoll();
            poseStack.popPose();
        }

        this.hasRenderedOnce = true;
        this.lastConfigVersion = state.configVersion();
    }

    @Override
    protected String getTextureLabel() {
        return "facehud_portrait";
    }
}