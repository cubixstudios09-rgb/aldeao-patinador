package com.patinador;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class IceFinder {
    /** Gelo normal com espaço para um aldeão em cima. */
    public static boolean isSkateable(ServerLevel level, BlockPos ice) {
        return level.hasChunkAt(ice)
                && level.getBlockState(ice).is(Blocks.ICE)
                && level.getBlockState(ice.above()).getCollisionShape(level, ice.above()).isEmpty()
                && level.getBlockState(ice.above(2)).getCollisionShape(level, ice.above(2)).isEmpty();
    }

    /** Retorna a posição (em cima do gelo) alcançável mais próxima, ou null. */
    public static BlockPos find(ServerLevel level, Villager villager) {
        BlockPos origin = villager.blockPosition();
        int r = Config.searchRadius;
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-r, -4, -r), origin.offset(r, 2, r))) {
            if (isSkateable(level, pos) && isPatch(level, pos)) {
                found.add(pos.immutable());
            }
        }
        found.sort(Comparator.comparingDouble(p -> p.distSqr(origin)));
        // No máximo 4 cálculos de caminho, espalhados pela lista.
        int step = Math.max(1, found.size() / 4);
        for (int i = 0, tries = 0; i < found.size() && tries < 4; i += step, tries++) {
            BlockPos target = found.get(i).above();
            Path path = villager.getNavigation().createPath(target, 0);
            if (path != null && path.canReach()) {
                return target;
            }
        }
        return null;
    }

    /** Exige pelo menos 6 blocos de gelo num quadrado 3x3. */
    private static boolean isPatch(ServerLevel level, BlockPos center) {
        int count = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (isSkateable(level, center.offset(x, 0, z))) {
                    count++;
                }
            }
        }
        return count >= 6;
    }
}
