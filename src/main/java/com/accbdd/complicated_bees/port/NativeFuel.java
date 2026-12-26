package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;

/** What a consumed item leaves behind. Most items leave nothing. */
public final class NativeFuel {
    private NativeFuel() {}
    public static ItemStack remainder(ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        var remainder = stack.getItem().getCraftingRemainder(stack);
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }
}
