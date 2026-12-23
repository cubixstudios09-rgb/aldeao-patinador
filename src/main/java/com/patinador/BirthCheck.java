package com.patinador;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Decide, uma única vez, se o recém-nascido é patinador. */
public final class BirthCheck {
    public static void run(Villager villager) {
        if (!villager.hasAttached(SkaterData.PENDING) || !villager.onGround()) {
            return;
        }
        var feet = villager.blockPosition();
        // Camadas de neve altas deixam os pés "dentro" do bloco; por isso olha também dois abaixo.
        boolean snowLayer = villager.level().getBlockState(feet).is(Blocks.SNOW);
        BlockState floor = villager.level().getBlockState(feet.below());
        if (matches(floor) || (snowLayer && matches(villager.level().getBlockState(feet)))) {
            villager.setAttached(SkaterData.SKATER, true);
        }
        villager.removeAttached(SkaterData.PENDING);
    }

    private static boolean matches(BlockState state) {
        return state.is(Blocks.ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || (state.is(Blocks.GRASS_BLOCK) && state.getValue(BlockStateProperties.SNOWY));
    }
}
