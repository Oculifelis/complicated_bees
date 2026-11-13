package com.accbdd.complicated_bees.block.entity;

import com.accbdd.complicated_bees.config.ServerConfig;
import com.accbdd.complicated_bees.registry.BlockEntitiesRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;

public class FurnaceGeneratorBlockEntity extends BaseGeneratorBlockEntity {
    public static final int BASE_GENERATE = ServerConfig.SERVER_CONFIG.furnaceGeneratorBaseEnergy.get();
    public static final int BASE_STORAGE = ServerConfig.SERVER_CONFIG.furnaceGeneratorBaseStorage.get();

    public FurnaceGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntitiesRegistration.FURNACE_GENERATOR_BLOCK_ENTITY.get(), pos, state, BASE_GENERATE, BASE_STORAGE);
    }

    @Override
    public boolean isValidInput(ItemStack stack) {
        return com.accbdd.complicated_bees.port.NativeFuel.burnTicks(this, stack, getItems()) > 0;
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return com.accbdd.complicated_bees.port.NativeFuel.burnTicks(this, stack, getItems());
    }
}
