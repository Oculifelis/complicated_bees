package com.accbdd.complicated_bees.port;

import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;

/** Resolves current fuel components against the generator's real world and input inventory. */
public final class NativeFuel {
    private NativeFuel() {}
    public static int burnTicks(BlockEntity block, ItemStack stack, ItemAccess slots) {
        if (stack.isEmpty()) return 0;
        if (!(block.getLevel() instanceof ServerLevel level)) return stack.has(DataComponents.COOKING_FUEL) ? 1 : 0;
        var contents = new SimpleContainer(slots.getSlots());
        for (int i = 0; i < slots.getSlots(); i++) contents.setItem(i, slots.getStackInSlot(i).copy());
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_ENTITY, block)
                .withParameter(LootContextParams.BLOCK_STATE, block.getBlockState())
                .withParameter(LootContextParams.CONTAINER, contents)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(block.getBlockPos()))
                .withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK, stack)
                .create(LootContextParamSets.CONTAINER_PROCESS);
        var context = new LootContext.Builder(params).create(Optional.empty());
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }
    public static ItemStack remainder(ItemStack stack) {
        var remainder = stack.getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }
}
