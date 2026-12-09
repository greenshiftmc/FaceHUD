package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import java.util.UUID;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "strm.emfcompat.core.PoseManager", remap = false)
public abstract class EmfCompatPoseManagerMixin {
    @Inject(
        method = "savePoses(Ljava/util/UUID;Ljava/lang/String;Lstrm/emfcompat/core/SavedPoses;Z)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipSavePoses(UUID uuid, String source, @Coerce Object poses, boolean updateFrame, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "clearPoses(Ljava/util/UUID;Ljava/lang/String;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipClearPoses(UUID uuid, String source, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "setRootPose(Ljava/util/UUID;Lstrm/emfcompat/core/PoseSnapshot;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipSetRootPose(UUID uuid, @Coerce Object pose, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "setBodyFollowDelta(Ljava/util/UUID;Lorg/joml/Vector3f;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipSetBodyFollowDelta(UUID uuid, Vector3f delta, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()) {
            ci.cancel();
        }
    }
}