package com.accbdd.complicated_bees.port;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.*;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/** Native storage retaining machine-side slot policies and the existing Items/Size save layout. */
public class ItemStackHandler extends ItemStacksResourceHandler implements MutableItemAccess {
    public ItemStackHandler() { this(1); }
    public ItemStackHandler(int size) { super(size); }
    public ItemStackHandler(NonNullList<ItemStack> stacks) { super(stacks); }
    public void setSize(int size) { setStacks(NonNullList.withSize(size, ItemStack.EMPTY)); }
    protected void validateSlotIndex(int slot) { java.util.Objects.checkIndex(slot, size()); }
    public int getSlots() { return size(); }
    public ItemStack getStackInSlot(int slot) { validateSlotIndex(slot); return stacks.get(slot); }
    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot); set(slot, ItemResource.of(stack), stack.getCount());
    }
    public int getSlotLimit(int slot) { return Item.ABSOLUTE_MAX_STACK_SIZE; }
    protected int getStackLimit(int slot, ItemStack stack) { return Math.min(getSlotLimit(slot), stack.getMaxStackSize()); }
    public boolean isItemValid(int slot, ItemStack stack) { return true; }
    @Override public boolean isValid(int slot, ItemResource resource) { return isItemValid(slot, resource.toStack(1)); }
    @Override protected int getCapacity(int slot, ItemResource resource) {
        return resource.isEmpty() ? getSlotLimit(slot) : Math.min(getSlotLimit(slot), resource.getMaxStackSize());
    }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (!isItemValid(slot, stack)) return stack;
        try (var tx = TransferScope.open()) {
            int inserted = insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) tx.commit();
            return inserted == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
        }
    }
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) return ItemStack.EMPTY;
        ItemStack current = getStackInSlot(slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        var resource = ItemResource.of(current);
        try (var tx = TransferScope.open()) {
            int extracted = extract(slot, resource, Math.min(amount, current.getMaxStackSize()), tx);
            if (!simulate) tx.commit();
            return resource.toStack(extracted);
        }
    }
    @Override protected void onContentsChanged(int slot, ItemStack previousContents) { onContentsChanged(slot); }
    protected void onContentsChanged(int slot) {}
    protected void onLoad() {}
    @Override public void serialize(ValueOutput output) {
        var items = output.list("Items", ItemStackWithSlot.CODEC);
        for (int i = 0; i < size(); i++) if (!stacks.get(i).isEmpty()) items.add(new ItemStackWithSlot(i, stacks.get(i)));
        output.putInt("Size", size());
    }
    @Override public void deserialize(ValueInput input) {
        setSize(input.getIntOr("Size", size()));
        for (var item : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
            if (item.isValidInContainer(size())) stacks.set(item.slot(), item.stack());
        }
    }
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        serialize(output); return output.buildResult();
    }
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
    }
}
