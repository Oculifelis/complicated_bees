package com.accbdd.complicated_bees.loot;

import com.accbdd.complicated_bees.bees.Species;
import com.accbdd.complicated_bees.block.entity.BeeNestBlockEntity;
import com.accbdd.complicated_bees.registry.EsotericRegistration;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class InheritHiveCombFunction extends LootItemConditionalFunction {
    public static final MapCodec<InheritHiveCombFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance).apply(instance, InheritHiveCombFunction::new)
    );

    public InheritHiveCombFunction(java.util.Optional<net.minecraft.core.Holder<LootItemCondition>> pPredicates) {
        super(pPredicates);
    }

    @Override
    public com.mojang.serialization.MapCodec<InheritHiveCombFunction> codec() { return CODEC; }

    @Override
    protected ItemStack run(ItemStack pStack, LootContext pContext) {
        BlockEntity blockEntity = pContext.getOptional(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof BeeNestBlockEntity) {
            Species species = ((BeeNestBlockEntity) blockEntity).getSpecies();
            return species.getProducts().getFirst().getStack();
        }
        return pStack;
    }

    public static Builder<?> set() {
        return simpleBuilder(InheritHiveCombFunction::new);
    }
}
