package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;

/** Direct machine-owned slot replacement, used by persistence and menu synchronization. */
public interface MutableItemAccess extends ItemAccess {
    void setStackInSlot(int slot, ItemStack stack);
}
