package com.accbdd.complicated_bees.port;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Live container slots for recipe inputs and the machine-side inventory view. */
public final class ContainerItems implements MutableItemAccess {
    private final Container container;
    public ContainerItems(Container container) { this.container = container; }
    public Container getInv() { return container; }
    public int getSlots() { return container.getContainerSize(); }
    public ItemStack getStackInSlot(int slot) { return container.getItem(slot); }
    public void setStackInSlot(int slot, ItemStack stack) { container.setItem(slot, stack); }
    public int getSlotLimit(int slot) { return container.getMaxStackSize(); }
    public boolean isItemValid(int slot, ItemStack stack) { return container.canPlaceItem(slot, stack); }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack current = container.getItem(slot);
        if (!isItemValid(slot, stack) || (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack))) return stack;
        int moved = Math.max(0, Math.min(stack.getCount(), Math.min(getSlotLimit(slot), stack.getMaxStackSize()) - current.getCount()));
        if (!simulate && moved > 0) {
            container.setItem(slot, stack.copyWithCount(current.getCount() + moved)); container.setChanged();
        }
        return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
    }
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack current = container.getItem(slot);
        if (amount <= 0 || current.isEmpty()) return ItemStack.EMPTY;
        int moved = Math.min(amount, current.getCount());
        if (simulate) return current.copyWithCount(moved);
        ItemStack result = container.removeItem(slot, moved); container.setChanged(); return result;
    }
    @Override public boolean equals(Object other) { return other instanceof ContainerItems items && container.equals(items.container); }
    @Override public int hashCode() { return container.hashCode(); }
}
