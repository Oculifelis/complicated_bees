package com.accbdd.complicated_bees.port;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** The synchronous inventory view used by bee machines; native automation owns its transaction. */
public interface ItemAccess {
    int getSlots();
    ItemStack getStackInSlot(int slot);
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);
    ItemStack extractItem(int slot, int amount, boolean simulate);
    int getSlotLimit(int slot);
    boolean isItemValid(int slot, ItemStack stack);

    static ItemAccess of(ResourceHandler<ItemResource> handler) {
        return new ItemAccess() {
            public int getSlots() { return handler.size(); }
            public ItemStack getStackInSlot(int slot) {
                return handler.getResource(slot).toStack(handler.getAmountAsInt(slot));
            }
            public int getSlotLimit(int slot) { return handler.getCapacityAsInt(slot, ItemResource.EMPTY); }
            public boolean isItemValid(int slot, ItemStack stack) { return handler.isValid(slot, ItemResource.of(stack)); }
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty()) return ItemStack.EMPTY;
                try (var tx = TransferScope.open()) {
                    int inserted = handler.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
                    if (!simulate) tx.commit();
                    return inserted == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
                }
            }
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (amount <= 0) return ItemStack.EMPTY;
                var resource = handler.getResource(slot);
                if (resource.isEmpty()) return ItemStack.EMPTY;
                try (var tx = TransferScope.open()) {
                    int extracted = handler.extract(slot, resource, amount, tx);
                    if (!simulate) tx.commit();
                    return resource.toStack(extracted);
                }
            }
        };
    }
}
