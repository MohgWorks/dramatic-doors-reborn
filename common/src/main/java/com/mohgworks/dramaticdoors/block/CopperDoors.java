package com.mohgworks.dramaticdoors.block;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * Weathering, waxing and scraping for the copper doors. Vanilla keeps these links in its own
 * maps (and the data-driven axe/honeycomb block transformers), so our doors keep their own and
 * handle honeycomb and axes themselves.
 */
public final class CopperDoors {
    /** unaffected -> exposed -> weathered -> oxidized */
    public static final BiMap<Block, Block> NEXT = HashBiMap.create();
    /** unwaxed -> waxed */
    public static final BiMap<Block, Block> WAXED = HashBiMap.create();

    private CopperDoors() {}

    public static Optional<Block> next(Block block) {
        return Optional.ofNullable(NEXT.get(block));
    }

    /** Returns a result if the item did something to the door, else null so normal use goes on. */
    public static @Nullable InteractionResult tryTransform(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        Block block = state.getBlock();
        Block target;
        int particles;
        Holder<SoundEvent> sound;
        if (stack.is(Items.HONEYCOMB) && WAXED.containsKey(block)) {
            target = WAXED.get(block);
            particles = LevelEvent.PARTICLES_WAX_ON;
            sound = SoundEvents.HONEYCOMB_WAX_ON;
        } else if (stack.is(ItemTags.AXES) && WAXED.inverse().containsKey(block)) {
            target = WAXED.inverse().get(block);
            particles = LevelEvent.PARTICLES_WAX_OFF;
            sound = SoundEvents.AXE_WAX_OFF;
        } else if (stack.is(ItemTags.AXES) && NEXT.inverse().containsKey(block)) {
            target = NEXT.inverse().get(block);
            particles = LevelEvent.PARTICLES_SCRAPE;
            sound = SoundEvents.AXE_SCRAPE;
        } else {
            return null;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
        }
        replaceWholeDoor(level, pos, state, target);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.levelEvent(player, particles, pos, 0);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, target.withPropertiesOf(state)));
        if (stack.is(Items.HONEYCOMB)) {
            stack.consume(1, player);
        } else {
            stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
        }
        return InteractionResult.SUCCESS;
    }

    /** Swaps every block of a short or tall door to {@code target}, keeping its state. */
    public static void replaceWholeDoor(Level level, BlockPos pos, BlockState state, Block target) {
        if (state.getBlock() instanceof TallDoorBlock) {
            BlockPos lower = TallDoorBlock.lowerPos(state, pos);
            for (int i = 0; i < 3; i++) {
                BlockPos partPos = lower.above(i);
                BlockState part = level.getBlockState(partPos);
                if (part.is(state.getBlock())) {
                    level.setBlock(partPos, target.withPropertiesOf(part), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        } else {
            level.setBlock(pos, target.withPropertiesOf(state), Block.UPDATE_ALL);
        }
    }
}
