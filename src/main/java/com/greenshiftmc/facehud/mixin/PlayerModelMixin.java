package com.greenshiftmc.facehud.mixin;

import com.greenshiftmc.facehud.FaceHudConfig;
import com.greenshiftmc.facehud.FaceHudContext;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerModel.class, priority = 2000, remap = false)
public abstract class PlayerModelMixin {
    @Unique
    private boolean facehud$hidBodyParts;

    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
        at = @At("HEAD")
    )
    private void facehud$restoreBodyParts(AvatarRenderState state, CallbackInfo ci) {
        if (this.facehud$hidBodyParts) {
            FaceHudContext.restoreModelVisibility((PlayerModel) (Object) this);
            this.facehud$hidBodyParts = false;
        }
    }

    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
        at = @At("TAIL")
    )
    private void facehud$isolateHead(AvatarRenderState state, CallbackInfo ci) {
        if (!FaceHudContext.isPortraitState(state)) {
            return;
        }
        PlayerModel self = (PlayerModel) (Object) this;
        self.root().resetPose();
        self.head.resetPose();
        self.hat.resetPose();

        self.root().visible = true;
        self.root().xScale = 1.0F;
        self.root().yScale = 1.0F;
        self.root().zScale = 1.0F;

        self.head.visible = true;
        self.head.xScale = 1.0F;
        self.head.yScale = 1.0F;
        self.head.zScale = 1.0F;
        self.hat.visible = FaceHudConfig.get().showHat;

        self.body.visible = false;
        self.rightArm.visible = false;
        self.leftArm.visible = false;
        self.rightLeg.visible = false;
        self.leftLeg.visible = false;
        self.jacket.visible = false;
        self.leftSleeve.visible = false;
        self.rightSleeve.visible = false;
        self.leftPants.visible = false;
        self.rightPants.visible = false;
        this.facehud$hidBodyParts = true;
        FaceHudContext.trackIsolatedModel(self);
    }
}