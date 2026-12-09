package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.player.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Model.class, remap = false)
public abstract class ModelMixin {
    @Inject(
        method = "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
        at = @At("RETURN")
    )
    private void facehud$restoreAfterModelRender(
            PoseStack poseStack,
            VertexConsumer consumer,
            int light,
            int overlay,
            int color,
            CallbackInfo ci
    ) {
        if ((Object) this instanceof PlayerModel) {
            FaceHudContext.restoreIsolatedModel();
        }
    }
}