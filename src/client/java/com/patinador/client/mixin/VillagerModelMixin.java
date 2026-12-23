package com.patinador.client.mixin;

import com.patinador.client.SkateAnim;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O aldeão vanilla só tem braços cruzados. Criamos dois braços soltos, com a mesma
 * textura, visíveis apenas durante a patinação.
 */
@Mixin(VillagerModel.class)
public abstract class VillagerModelMixin {
    @Unique private ModelPart patinador$arms;
    @Unique private ModelPart patinador$rightArm;
    @Unique private ModelPart patinador$leftArm;
    @Unique private ModelPart patinador$rightLeg;
    @Unique private ModelPart patinador$leftLeg;

    @Inject(method = "createBodyModel", at = @At("RETURN"))
    private static void patinador$addArms(CallbackInfoReturnable<MeshDefinition> cir) {
        PartDefinition root = cir.getReturnValue().getRoot();
        root.addOrReplaceChild("skate_right_arm", CubeListBuilder.create()
                .texOffs(44, 22).addBox(-2, -2, -2, 4, 8, 4)
                .texOffs(40, 38).addBox(-2, 6, -2, 4, 4, 4), PartPose.offset(-6, 2, 0));
        root.addOrReplaceChild("skate_left_arm", CubeListBuilder.create()
                .texOffs(44, 22).mirror().addBox(-2, -2, -2, 4, 8, 4)
                .texOffs(40, 38).addBox(-2, 6, -2, 4, 4, 4), PartPose.offset(6, 2, 0));
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void patinador$find(ModelPart root, CallbackInfo ci) {
        if (root.hasChild("skate_right_arm") && root.hasChild("arms")) {
            patinador$arms = root.getChild("arms");
            patinador$rightArm = root.getChild("skate_right_arm");
            patinador$leftArm = root.getChild("skate_left_arm");
            patinador$rightArm.visible = false;
            patinador$leftArm.visible = false;
        }
        if (root.hasChild("right_leg") && root.hasChild("left_leg")) {
            patinador$rightLeg = root.getChild("right_leg");
            patinador$leftLeg = root.getChild("left_leg");
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V", at = @At("TAIL"))
    private void patinador$animate(VillagerRenderState state, CallbackInfo ci) {
        SkateAnim anim = ((FabricRenderState) state).getData(SkateAnim.KEY);
        if (patinador$rightArm != null) {
            patinador$arms.visible = anim == null;
            patinador$rightArm.visible = anim != null;
            patinador$leftArm.visible = anim != null;
        }
        if (anim == null) {
            return;
        }
        float stride = Mth.sin(anim.age() * 0.3F);
        if (patinador$rightArm != null) {
            float open = 1.0F + anim.arms();
            float other = 1.0F - anim.arms();
            if (anim.airborne()) {
                open = other = 2.0F;
            }
            patinador$rightArm.zRot = open;
            patinador$leftArm.zRot = -other;
            patinador$rightArm.xRot = stride * 0.35F;
            patinador$leftArm.xRot = -stride * 0.35F;
        }
        if (patinador$rightLeg != null) {
            float push = Math.min(1, anim.speed() * 8);
            patinador$rightLeg.xRot = Math.max(0, stride) * 0.7F * push;
            patinador$leftLeg.xRot = Math.max(0, -stride) * 0.7F * push;
            patinador$rightLeg.zRot = Math.max(0, stride) * 0.3F * push + anim.landing() * 0.25F;
            patinador$leftLeg.zRot = -Math.max(0, -stride) * 0.3F * push - anim.landing() * 0.25F;
            if (anim.airborne()) {
                patinador$rightLeg.xRot = -0.5F;
                patinador$leftLeg.xRot = 0.4F;
            }
        }
    }
}
