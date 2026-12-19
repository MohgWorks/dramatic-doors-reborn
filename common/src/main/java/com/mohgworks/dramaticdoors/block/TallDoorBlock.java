package com.mohgworks.dramaticdoors.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * A door three blocks tall. It extends the vanilla door so mobs, pathfinding, wind charges and
 * other mods that look for doors treat it like one. The vanilla HALF property is kept (the
 * vanilla constructor sets it): LOWER on the bottom third, UPPER on the other two.
 */
public class TallDoorBlock extends DoorBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<TripleBlockPart> THIRD = EnumProperty.create("third", TripleBlockPart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public TallDoorBlock(BlockSetType type, Properties properties) {
        super(type, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(THIRD, TripleBlockPart.LOWER).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(THIRD, WATERLOGGED);
    }

    public static BlockState withThird(BlockState state, TripleBlockPart third) {
        return state.setValue(THIRD, third).setValue(HALF, third == TripleBlockPart.LOWER ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
    }

    public static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return pos.below(state.getValue(THIRD).offset());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        TripleBlockPart third = state.getValue(THIRD);
        if (direction.getAxis() == Direction.Axis.Y) {
            boolean partnerSide = (direction == Direction.UP && third != TripleBlockPart.UPPER)
                    || (direction == Direction.DOWN && third != TripleBlockPart.LOWER);
            if (partnerSide) {
                // The block next to us in the door must be another third of a tall door.
                if (neighbourState.getBlock() instanceof TallDoorBlock && neighbourState.getValue(THIRD) != third) {
                    // Copy open/powered/facing/hinge (and a weathering or waxing change) from our partner.
                    return withThird(neighbourState, third).setValue(WATERLOGGED, state.getValue(WATERLOGGED));
                }
                return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }
            if (third == TripleBlockPart.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)) {
                return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }
        }
        return state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && (player.preventsBlockDrops() || !player.hasCorrectToolForDrops(state))
                && state.getValue(THIRD) != TripleBlockPart.LOWER) {
            // Creative (or wrong tool): remove the bottom third first so nothing drops.
            BlockPos lower = lowerPos(state, pos);
            BlockState lowerState = level.getBlockState(lower);
            if (lowerState.is(this) && lowerState.getValue(THIRD) == TripleBlockPart.LOWER) {
                BlockState replacement = lowerState.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(lower, replacement, 35);
                level.levelEvent(player, 2001, lower, Block.getId(lowerState));
            }
        }
        // DoorBlock's own version adds the usual particles, piglin anger and game event.
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxY() - 1
                || !level.getBlockState(pos.above()).canBeReplaced(context)
                || !level.getBlockState(pos.above(2)).canBeReplaced(context)) {
            return null;
        }
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above()) || level.hasNeighborSignal(pos.above(2));
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(HINGE, DoorPlacement.hinge(context, this, 3))
                .setValue(POWERED, powered)
                .setValue(OPEN, powered)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(THIRD, TripleBlockPart.LOWER)
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack itemStack) {
        level.setBlock(pos.above(), withThird(state, TripleBlockPart.MIDDLE)
                .setValue(WATERLOGGED, level.getFluidState(pos.above()).is(Fluids.WATER)), 3);
        level.setBlock(pos.above(2), withThird(state, TripleBlockPart.UPPER)
                .setValue(WATERLOGGED, level.getFluidState(pos.above(2)).is(Fluids.WATER)), 3);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult copper = CopperDoors.tryTransform(stack, state, level, pos, player, hand);
        return copper != null ? copper : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        BlockPos lower = lowerPos(state, pos);
        boolean signal = level.hasNeighborSignal(lower) || level.hasNeighborSignal(lower.above()) || level.hasNeighborSignal(lower.above(2));
        if (!this.defaultBlockState().is(block) && signal != state.getValue(POWERED)) {
            if (signal != state.getValue(OPEN)) {
                DoorSounds.play(this, null, level, pos, signal);
                level.gameEvent(null, signal ? net.minecraft.world.level.gameevent.GameEvent.BLOCK_OPEN : net.minecraft.world.level.gameevent.GameEvent.BLOCK_CLOSE, pos);
            }
            level.setBlock(pos, state.setValue(POWERED, signal).setValue(OPEN, signal), 2);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return state.getValue(THIRD) == TripleBlockPart.LOWER ? belowState.isFaceSturdy(level, below, Direction.UP) : belowState.is(this);
    }

    @Override
    protected long getSeed(BlockState state, BlockPos pos) {
        BlockPos lower = lowerPos(state, pos);
        return Mth.getSeed(lower.getX(), lower.getY(), lower.getZ());
    }

    /** Kept for other code that wants to ask which hinge a door is on. */
    public static boolean isRightHinged(BlockState state) {
        return state.getValue(HINGE) == DoorHingeSide.RIGHT;
    }

    public static boolean isTallDoor(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof TallDoorBlock;
    }
}
