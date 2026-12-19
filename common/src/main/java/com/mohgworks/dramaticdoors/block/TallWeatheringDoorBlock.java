package com.mohgworks.dramaticdoors.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** A copper tall door that oxidizes over time, like vanilla copper doors. */
public class TallWeatheringDoorBlock extends TallDoorBlock implements WeatheringCopper {
    private final WeatheringCopper.WeatherState weatherState;

    public TallWeatheringDoorBlock(BlockSetType type, WeatheringCopper.WeatherState weatherState, Properties properties) {
        super(type, properties);
        this.weatherState = weatherState;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(TallDoorBlock.THIRD) == TripleBlockPart.LOWER) {
            this.changeOverTime(state, level, pos, random);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        // Decided from our own age, not the NEXT map: block state caches can be built before that map is filled.
        return this.weatherState != WeatheringCopper.WeatherState.OXIDIZED;
    }

    @Override
    public Optional<BlockState> getNext(BlockState state) {
        return CopperDoors.next(state.getBlock()).map(block -> block.withPropertiesOf(state));
    }

    @Override
    public WeatheringCopper.WeatherState getAge() {
        return this.weatherState;
    }
}
