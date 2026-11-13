package com.accbdd.complicated_bees.worldgen;

import com.accbdd.complicated_bees.registry.BlockEntitiesRegistration;
import com.accbdd.complicated_bees.registry.BlocksRegistration;
import com.accbdd.complicated_bees.registry.SpeciesRegistration;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Native feature retaining the existing species configuration and nest placement. */
public record ComplicatedHiveFeature(ComplicatedHiveFeatureConfiguration config) implements Feature {
    public static final MapCodec<ComplicatedHiveFeature> CODEC = ComplicatedHiveFeatureConfiguration.CODEC
            .fieldOf("config").xmap(ComplicatedHiveFeature::new, ComplicatedHiveFeature::config);
    @Override public MapCodec<? extends Feature> codec() { return CODEC; }
    @Override public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        level.setBlock(origin, BlocksRegistration.BEE_NEST.get().defaultBlockState(), 2);
        level.getBlockEntity(origin, BlockEntitiesRegistration.BEE_NEST_ENTITY.get()).ifPresent(be ->
                be.setSpecies(SpeciesRegistration.getFromIdentifier(Identifier.tryParse(config.speciesKey()))));
        return true;
    }
}
