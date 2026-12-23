package com.patinador.client.mixin;

import com.patinador.SkaterData;
import com.patinador.Trick;
import com.patinador.client.SkateAnim;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerRenderer.class)
public abstract class VillagerRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/villager/Villager;Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V",
            at = @At("TAIL"))
    private void patinador$extract(Villager villager, VillagerRenderState state, float partialTick, CallbackInfo ci) {
        Long packed = villager.getAttached(SkaterData.ANIMATION);
        SkateAnim anim = null;
        if (packed != null) {
            float time = Math.max(0, villager.level().getGameTime() - (packed >> 4) + partialTick);
            float speed = (float) villager.getDeltaMovement().horizontalDistance();
            // no cliente a velocidade vem do deslocamento entre ticks
            speed = Math.max(speed, (float) Math.hypot(villager.getX() - villager.xo, villager.getZ() - villager.zo));
            anim = new SkateAnim(Trick.byId((int) (packed & 15)), time, villager.tickCount + partialTick,
                    speed, Mth.wrapDegrees(villager.yBodyRot - villager.yBodyRotO));
        }
        ((FabricRenderState) state).setData(SkateAnim.KEY, anim);
    }
}
