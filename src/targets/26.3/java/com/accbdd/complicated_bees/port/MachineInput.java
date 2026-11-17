package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** Native recipe input retaining the live machine slot contents. */
public record MachineInput(ItemAccess inventory) implements RecipeInput {
    public int size() { return inventory.getSlots(); }
    public ItemStack getItem(int slot) { return inventory.getStackInSlot(slot); }
}
