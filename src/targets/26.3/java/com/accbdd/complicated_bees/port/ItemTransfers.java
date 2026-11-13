package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;

/** Inserts into each permitted slot without changing the caller's remainder accounting. */
public final class ItemTransfers {
    private ItemTransfers() {}
    public static ItemStack insertItem(ItemAccess inventory, ItemStack stack, boolean simulate) {
        if (inventory == null || stack.isEmpty()) return stack;
        ItemStack remaining = stack;
        for (int i = 0; i < inventory.getSlots() && !remaining.isEmpty(); i++) {
            remaining = inventory.insertItem(i, remaining, simulate);
        }
        return remaining;
    }
}
