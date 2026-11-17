package com.accbdd.complicated_bees.port;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.world.inventory.StackCopySlot;

/** Native menu slot over a machine's writable synchronous view. */
public class MachineSlot extends StackCopySlot {
    private final ItemAccess inventory;
    private final MutableItemAccess writable;
    public MachineSlot(ItemAccess inventory, int index, int x, int y) {
        super(index, x, y); this.inventory = inventory;
        if (!(inventory instanceof MutableItemAccess mutable)) throw new IllegalArgumentException("Menu requires writable machine slots");
        writable = mutable;
    }
    @Override protected ItemStack getStackCopy() { return inventory.getStackInSlot(getSlotIndex()).copy(); }
    @Override protected void setStackCopy(ItemStack stack) { writable.setStackInSlot(getSlotIndex(), stack); onContentsChanged(); }
    @Override public boolean mayPlace(ItemStack stack) { return inventory.isItemValid(getSlotIndex(), stack); }
    @Override public boolean mayPickup(Player player) { return !inventory.extractItem(getSlotIndex(), 1, true).isEmpty(); }
    @Override public int getMaxStackSize() { return inventory.getSlotLimit(getSlotIndex()); }
    @Override public int getMaxStackSize(ItemStack stack) { return Math.min(getMaxStackSize(), stack.getMaxStackSize()); }
    @Override public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {}
    protected void onContentsChanged() {}
    public ItemAccess getItemHandler() { return inventory; }
}
