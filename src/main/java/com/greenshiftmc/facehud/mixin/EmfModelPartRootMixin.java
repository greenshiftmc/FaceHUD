package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "traben.entity_model_features.models.parts.EMFModelPartRoot", remap = false)
public abstract class EmfModelPartRootMixin {
    @Inject(method = "animate()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void facehud$skipAnimateDuringPortrait(CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }

    @Inject(method = "animateNoPause()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void facehud$skipAnimateNoPauseDuringPortrait(CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }
}