package com.patinador.mixin;

import com.patinador.BirthCheck;
import com.patinador.SkaterData;
import com.patinador.SkatingController;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerMixin {
    @Unique
    private SkatingController patinador$controller;

    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void patinador$born(ServerLevelAccessor level, DifficultyInstance difficulty,
                                EntitySpawnReason reason, SpawnGroupData data,
                                CallbackInfoReturnable<SpawnGroupData> cir) {
        // Conversão (ex.: zumbi curado) não é nascimento.
        if (reason != EntitySpawnReason.CONVERSION) {
            ((Villager) (Object) this).setAttached(SkaterData.PENDING, true);
        }
    }

    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void patinador$tick(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        BirthCheck.run(self);
        if (self.hasAttached(SkaterData.SKATER)) {
            if (patinador$controller == null) {
                patinador$controller = new SkatingController(self);
            }
            patinador$controller.tick(level);
        }
    }
}
