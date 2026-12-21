package com.elementaltomes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Raises temporary pillars of ground that carry whatever is standing on them, then crumbles them away. */
final class Terrain {
    private Terrain() {}

    /** The top solid block at or below startY in this column, or null (air gap, fluid, bedrock...). */
    static BlockPos groundTop(ServerLevel l, int x, int startY, int z) {
        for (int y = startY; y > startY - 8; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (l.isOutsideBuildHeight(pos)) {
                return null;
            }
            BlockState s = l.getBlockState(pos);
            if (!s.isAir()) {
                if (!s.getFluidState().isEmpty() || s.getDestroySpeed(l, pos) < 0) {
                    return null;
                }
                return pos;
            }
        }
        return null;
    }

    /**
     * Grows a column above each base block, one layer every stepTicks, lifting anything standing in the way.
     * After holdTicks the layers crumble. material == null copies each column's own ground block.
     */
    static void raise(ServerLevel l, List<BlockPos> bases, int height, int stepTicks, int holdTicks,
                      BlockState material, ParticleOptions fx) {
        Map<BlockPos, BlockState> mats = new HashMap<>();
        for (BlockPos b : bases) {
            mats.put(b, material != null ? material : l.getBlockState(b));
        }

        for (int k = 1; k <= height; k++) {
            int layer = k;
            Scheduler.later(layer * stepTicks, () -> {
                Set<LivingEntity> lifted = new HashSet<>();
                for (BlockPos base : bases) {
                    BlockPos pos = base.above(layer);
                    if (l.isOutsideBuildHeight(pos) || !l.getBlockState(pos).isAir()) {
                        continue;
                    }
                    AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1);
                    for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, box)) {
                        if (lifted.add(e)) {
                            Fx.tpTo(l, e, e.position().add(0, 1, 0));
                            e.resetFallDistance();
                        }
                    }
                    l.setBlock(pos, mats.get(base), 3);
                    Fx.particles(l, fx, Vec3.atCenterOf(pos).add(0, 0.6, 0), 8, 0.4, 0.05);
                }
            });
        }

        int start = height * stepTicks + holdTicks;
        for (int k = height; k >= 1; k--) {
            int layer = k;
            Scheduler.later(start + (height - k) * 2, () -> {
                for (BlockPos base : bases) {
                    BlockPos pos = base.above(layer);
                    if (l.getBlockState(pos).is(mats.get(base).getBlock())) {
                        l.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        Fx.particles(l, fx, Vec3.atCenterOf(pos), 6, 0.4, 0.05);
                    }
                }
            });
        }
    }
}
