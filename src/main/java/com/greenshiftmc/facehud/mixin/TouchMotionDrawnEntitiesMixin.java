package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudContext;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "strm.touchnmotion.interaction.DrawnEntities", remap = false)
public abstract class TouchMotionDrawnEntitiesMixin {
    @Inject(
        method = "filled(Ljava/lang/Object;Lnet/minecraft/world/entity/LivingEntity;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$skipRegisterPortrait(Object state, LivingEntity entity, CallbackInfo ci) {
        if (FaceHudContext.isRenderingPortrait()
                || (state instanceof EntityRenderState ers && FaceHudContext.isPortraitState(ers))) {
            ci.cancel();
        }
    }

    @Inject(
        method = "of(Ljava/lang/Object;)Lnet/minecraft/world/entity/LivingEntity;",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void facehud$hidePortraitFromTouchMotion(Object state, CallbackInfoReturnable<LivingEntity> cir) {
        if (FaceHudContext.isRenderingPortrait()
                || (state instanceof EntityRenderState ers && FaceHudContext.isPortraitState(ers))) {
            cir.setReturnValue(null);
        }
    }
}