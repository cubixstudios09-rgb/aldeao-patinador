package com.patinador.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.patinador.client.SkateAnim;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gira e inclina o corpo inteiro. Só age se o estado tiver dados de patinação. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void patinador$lean(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale,
                                CallbackInfo ci) {
        SkateAnim anim = ((FabricRenderState) state).getData(SkateAnim.KEY);
        if (anim == null) {
            return;
        }
        pose.mulPose(Axis.YP.rotationDegrees(-anim.spin()));
        float bank = Mth.clamp(-anim.turn() * 3.0F, -18, 18) + anim.sway();
        pose.mulPose(Axis.ZP.rotationDegrees(bank));
        float pitch = 6 + Math.min(anim.speed(), 0.25F) * 40 + anim.landing() * 8;
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
    }
}
