package com.greenshiftmc.facehud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public final class FaceHudClient implements ClientModInitializer {
    public static final String MOD_ID = "facehud";

    @Override
    public void onInitializeClient() {
        FaceHudConfig.load();

        PictureInPictureRendererRegistry.register(ctx ->
                new FaceHudPipRenderer(ctx.minecraft().getEntityRenderDispatcher())
        );

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "portrait"),
                FaceHudRenderer::renderHud
        );
    }
}