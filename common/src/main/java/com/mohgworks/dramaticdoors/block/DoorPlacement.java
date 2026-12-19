package com.mohgworks.dramaticdoors.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

final class DoorPlacement {
    private DoorPlacement() {}

    /**
     * Vanilla's hinge rule (DoorBlock.getHinge) for a door of any height: hinge towards solid
     * blocks, away from a matching door so the two make a double door, else by click position.
     */
    static DoorHingeSide hinge(BlockPlaceContext context, DoorBlock door, int height) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();
        Direction left = facing.getCounterClockWise();
        Direction right = facing.getClockWise();
        int balance = 0;
        // Vanilla looks at the two lowest blocks on each side; we do the same so short and tall
        // doors pick the same hinge a normal door would.
        for (int dy = 0; dy < Math.min(height, 2); dy++) {
            BlockPos l = pos.above(dy).relative(left);
            BlockPos r = pos.above(dy).relative(right);
            if (level.getBlockState(l).isCollisionShapeFullBlock(level, l)) balance--;
            if (level.getBlockState(r).isCollisionShapeFullBlock(level, r)) balance++;
        }
        boolean doorLeft = isLowerDoor(level.getBlockState(pos.relative(left)), door);
        boolean doorRight = isLowerDoor(level.getBlockState(pos.relative(right)), door);
        if ((!doorLeft || doorRight) && balance <= 0) {
            if ((!doorRight || doorLeft) && balance >= 0) {
                int stepX = facing.getStepX();
                int stepZ = facing.getStepZ();
                Vec3 click = context.getClickLocation();
                double clickX = click.x - pos.getX();
                double clickZ = click.z - pos.getZ();
                return (stepX >= 0 || !(clickZ < 0.5)) && (stepX <= 0 || !(clickZ > 0.5)) && (stepZ >= 0 || !(clickX > 0.5)) && (stepZ <= 0 || !(clickX < 0.5))
                        ? DoorHingeSide.LEFT
                        : DoorHingeSide.RIGHT;
            }
            return DoorHingeSide.LEFT;
        }
        return DoorHingeSide.RIGHT;
    }

    private static boolean isLowerDoor(BlockState state, DoorBlock door) {
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
    }
}
