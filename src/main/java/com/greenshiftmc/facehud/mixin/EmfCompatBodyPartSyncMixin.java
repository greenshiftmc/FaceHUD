package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import java.util.UUID;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "strm.emfcompat.core.BodyPartSync", remap = false)
public abstract class EmfCompatBodyPartSyncMixin {
    @Inject(
        method = "captureBase(Ljava/util/UUID;Ljava/lang/String;Lnet/minecraft/client/model/geom/ModelPart;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipCaptureBase(UUID uuid, String part, ModelPart modelPart, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "captureCurrent(Ljava/util/UUID;Ljava/lang/String;Lnet/minecraft/client/model/geom/ModelPart;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipCaptureCurrent(UUID uuid, String part, ModelPart modelPart, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }
}