package com.greenshiftmc.facehud;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record FaceHudRenderState(
        AvatarRenderState avatarState,
        boolean mode3d,
        float yawDegrees,
        float pitchDegrees,
        int x0,
        int y0,
        int x1,
        int y1,
        float scale,
        boolean useCachedTexture,
        int configVersion,
        ScreenRectangle scissorArea,
        ScreenRectangle bounds
) implements PictureInPictureRenderState {
    public FaceHudRenderState(
            AvatarRenderState avatarState,
            boolean mode3d,
            float yawDegrees,
            float pitchDegrees,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            boolean useCachedTexture,
            int configVersion,
            ScreenRectangle scissorArea
    ) {
        this(
                avatarState,
                mode3d,
                yawDegrees,
                pitchDegrees,
                x0,
                y0,
                x1,
                y1,
                scale,
                useCachedTexture,
                configVersion,
                scissorArea,
                PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea)
        );
    }
}