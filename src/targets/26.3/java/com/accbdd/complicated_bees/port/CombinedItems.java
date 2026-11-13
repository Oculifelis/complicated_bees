package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;

/** One contiguous slot view over the machine's separately owned inventories. */
public final class CombinedItems implements MutableItemAccess {
    private final MutableItemAccess[] parts;
    private final int[] ends;
    private final int size;
    public CombinedItems(MutableItemAccess... parts) {
        this.parts = parts.clone(); ends = new int[parts.length]; int total = 0;
        for (int i = 0; i < parts.length; i++) ends[i] = total += parts[i].getSlots();
        size = total;
    }
    private int part(int slot) {
        java.util.Objects.checkIndex(slot, size);
        for (int i = 0; i < ends.length; i++) if (slot < ends[i]) return i;
        throw new IndexOutOfBoundsException(slot);
    }
    private int local(int slot, int part) { return slot - (part == 0 ? 0 : ends[part - 1]); }
    public int getSlots() { return size; }
    public ItemStack getStackInSlot(int slot) { int p = part(slot); return parts[p].getStackInSlot(local(slot, p)); }
    public void setStackInSlot(int slot, ItemStack stack) { int p = part(slot); parts[p].setStackInSlot(local(slot, p), stack); }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { int p = part(slot); return parts[p].insertItem(local(slot, p), stack, simulate); }
    public ItemStack extractItem(int slot, int amount, boolean simulate) { int p = part(slot); return parts[p].extractItem(local(slot, p), amount, simulate); }
    public int getSlotLimit(int slot) { int p = part(slot); return parts[p].getSlotLimit(local(slot, p)); }
    public boolean isItemValid(int slot, ItemStack stack) { int p = part(slot); return parts[p].isItemValid(local(slot, p), stack); }
}
