package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AvatarRenderer.class, remap = false)
public abstract class AvatarRendererMixin {
    @Inject(
        method = "renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V",
        at = @At("HEAD")
    )
    private void facehud$restoreBeforeFirstPersonHand(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            Identifier texture,
            ModelPart arm,
            boolean showSleeve,
            CallbackInfo ci
    ) {
        FaceHudContext.restoreIsolatedModel();
    }
}