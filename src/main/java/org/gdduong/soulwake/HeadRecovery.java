package org.gdduong.soulwake;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public final class HeadRecovery {
    static final String ORIGIN = "soulwake:death_location";

    private HeadRecovery() {}

    public static void recover(ItemEntity item, ServerLevel current) {
        var server = current.getServer();
        var origin = item.getItem().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().read(ORIGIN, GlobalPos.CODEC);
        item.setDeltaMovement(Vec3.ZERO);
        item.clearFire();
        item.fallDistance = 0;
        if (origin.isPresent() && returnNear(item, current, origin.get())) return;
        var spawn = server.getRespawnData().globalPos();
        if (returnNear(item, current, spawn)) return;

        // A void-only world may have no floor even at spawn.
        item.setNoGravity(true);
        var world = server.getLevel(spawn.dimension());
        if (world == null || !move(item, world, spawn.pos().above())) {
            item.teleportTo(item.getX(), current.getMinY() + 2, item.getZ());
        }
    }

    private static boolean returnNear(ItemEntity item, ServerLevel current, GlobalPos origin) {
        var world = current.getServer().getLevel(origin.dimension());
        if (world == null) return false;
        BlockPos center = origin.pos();
        if (!world.getWorldBorder().isWithinBounds(center)) return false;
        // Prefer the actual cave or platform over the surface far above it.
        if (center.getY() >= world.getMinY()) {
            for (BlockPos pos : BlockPos.withinManhattan(center, 6)) {
                if (safe(world, pos)) return move(item, world, pos);
            }
        }
        // A void death has no usable Y coordinate. Search outwards for land.
        for (BlockPos column : BlockPos.spiralAround(center, 16, Direction.EAST, Direction.SOUTH)) {
            BlockPos pos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (safe(world, pos)) return move(item, world, pos);
        }
        return false;
    }

    private static boolean safe(ServerLevel world, BlockPos pos) {
        if (pos.getY() <= world.getMinY() || pos.getY() >= world.getMaxY()
                || !world.getWorldBorder().isWithinBounds(pos)
                || !world.isEmptyBlock(pos) || !world.isEmptyBlock(pos.above())) return false;
        var floor = world.getBlockState(pos.below());
        return floor.isFaceSturdy(world, pos.below(), Direction.UP)
                && !floor.is(Blocks.MAGMA_BLOCK) && !floor.is(Blocks.CACTUS)
                && !floor.is(Blocks.BEDROCK) && floor.getFluidState().isEmpty();
    }

    private static boolean move(ItemEntity item, ServerLevel world, BlockPos pos) {
        return item.teleportTo(world, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                Set.of(), 0, 0, false);
    }
}
