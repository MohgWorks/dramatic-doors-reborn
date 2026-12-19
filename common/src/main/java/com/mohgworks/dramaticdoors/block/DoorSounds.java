package com.mohgworks.dramaticdoors.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import org.jspecify.annotations.Nullable;

final class DoorSounds {
    private DoorSounds() {}

    /** Same sound DoorBlock plays (its own helper is private). */
    static void play(DoorBlock door, @Nullable Entity entity, Level level, BlockPos pos, boolean open) {
        level.playSound(entity, pos, open ? door.type().doorOpen() : door.type().doorClose(), SoundSource.BLOCKS,
                1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
    }
}
