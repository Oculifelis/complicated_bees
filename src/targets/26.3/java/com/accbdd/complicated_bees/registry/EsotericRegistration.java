package com.accbdd.complicated_bees.registry;

import com.accbdd.complicated_bees.component.Bee;
import com.accbdd.complicated_bees.loot.InheritHiveCombFunction;
import com.accbdd.complicated_bees.loot.InheritHiveSpeciesFunction;
import com.accbdd.complicated_bees.recipe.*;
import com.accbdd.complicated_bees.recipe.mutation.MutationRecipe;
import com.accbdd.complicated_bees.worldgen.ComplicatedBeenestDecorator;
import com.accbdd.complicated_bees.worldgen.ComplicatedHiveFeature;
import com.accbdd.complicated_bees.worldgen.ComplicatedHiveFeatureConfiguration;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.accbdd.complicated_bees.ComplicatedBees.MODID;

public class EsotericRegistration {
    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_ITEM_FUNCTION_REGISTER = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, MODID);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_REGISTER = DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, MODID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_REGISTER = DeferredRegister.create(Registries.FEATURE_TYPE, MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPE_REGISTER = DeferredRegister.create(Registries.RECIPE_TYPE, MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZER_REGISTER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPE = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPE = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);

    public static EnumProperty<AssembledStatus> ASSEMBLED = EnumProperty.create("assembled", AssembledStatus.class);

    public enum AssembledStatus implements StringRepresentable {
        none,
        side,
        top;

        @Override
        public String getSerializedName() {
            return toString();
        }
    }

    public static final Supplier<SimpleParticleType> BEE_PARTICLE = PARTICLE_TYPE.register("bee",
            () -> new SimpleParticleType(true));

    public static final Supplier<MapCodec<com.accbdd.complicated_bees.loot.CopyMachineDataFunction>> COPY_MACHINE_DATA = LOOT_ITEM_FUNCTION_REGISTER.register("copy_machine_data", () -> com.accbdd.complicated_bees.loot.CopyMachineDataFunction.CODEC);

    public static final Supplier<MapCodec<InheritHiveSpeciesFunction>> INHERIT_HIVE = LOOT_ITEM_FUNCTION_REGISTER.register("inherit_hive_species",
            () -> InheritHiveSpeciesFunction.CODEC);
    public static final Supplier<MapCodec<InheritHiveCombFunction>> INHERIT_COMB = LOOT_ITEM_FUNCTION_REGISTER.register("inherit_hive_comb",
            () -> InheritHiveCombFunction.CODEC);

    public static final Supplier<TreeDecoratorType<ComplicatedBeenestDecorator>> COMPLICATED_BEENEST_DECORATOR = TREE_DECORATOR_REGISTER.register("bee_nest_decorator",
            () -> new TreeDecoratorType<>(ComplicatedBeenestDecorator.CODEC));

    public static final Supplier<MapCodec<ComplicatedHiveFeature>> COMPLICATED_HIVE_FEATURE = FEATURE_REGISTER.register("complicated_bee_nest",
            () -> ComplicatedHiveFeature.CODEC);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CentrifugeRecipe>> CENTRIFUGE_RECIPE = RECIPE_TYPE_REGISTER.register("centrifuge",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "centrifuge")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MutatorRecipe>> MUTATOR_RECIPE = RECIPE_TYPE_REGISTER.register("mutator",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "mutator")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<TempUnitRecipe>> TEMP_UNIT_RECIPE = RECIPE_TYPE_REGISTER.register("temp_unit",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "temp_unit")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<HydroRecipe>> HYDROREGULATOR_RECIPE = RECIPE_TYPE_REGISTER.register("hydroregulator",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "hydroregulator")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<HoneyGeneratorRecipe>> HONEY_GENERATOR_RECIPE = RECIPE_TYPE_REGISTER.register("honey_generator",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "honey_generator")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<MutationRecipe>> MUTATION_RECIPE = RECIPE_TYPE_REGISTER.register("mutation",
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(MODID, "mutation")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CentrifugeRecipe>> CENTRIFUGE_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("centrifuge",
            () -> new RecipeSerializer<>(CentrifugeRecipe.Serializer.CODEC, CentrifugeRecipe.Serializer.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MutatorRecipe>> MUTATOR_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("mutator",
            () -> new RecipeSerializer<>(MutatorRecipe.Serializer.CODEC, MutatorRecipe.Serializer.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TempUnitRecipe>> TEMP_UNIT_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("temp_unit",
            () -> new RecipeSerializer<>(TempUnitRecipe.Serializer.CODEC, TempUnitRecipe.Serializer.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HydroRecipe>> HYDROREGULATOR_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("hydroregulator",
            () -> new RecipeSerializer<>(HydroRecipe.Serializer.CODEC, HydroRecipe.Serializer.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HoneyGeneratorRecipe>> HONEY_GENERATOR_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("honey_generator",
            () -> new RecipeSerializer<>(HoneyGeneratorRecipe.Serializer.CODEC, HoneyGeneratorRecipe.Serializer.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MutationRecipe>> MUTATION_RECIPE_SERIALIZER = RECIPE_SERIALIZER_REGISTER.register("mutation",
            () -> new RecipeSerializer<>(MutationRecipe.Serializer.MUTATION_CODEC, MutationRecipe.Serializer.MUTATION_STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Bee>> BEE = DATA_COMPONENT_TYPE.registerComponentType("bee",
            builder -> builder.persistent(Bee.CODEC).networkSynchronized(Bee.STREAM_CODEC).cacheEncoding());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Identifier>> COMB_TYPE = DATA_COMPONENT_TYPE.registerComponentType("comb_type",
            builder -> builder.persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).cacheEncoding());
}
