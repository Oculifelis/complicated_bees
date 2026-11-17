package com.accbdd.complicated_bees.screen.slot;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.accbdd.complicated_bees.port.ItemAccess;
import com.accbdd.complicated_bees.port.MachineSlot;

public class ItemSlot extends MachineSlot {
    private final Item item;

    public ItemSlot(ItemAccess itemHandler, int index, int xPosition, int yPosition, Item item) {
        super(itemHandler, index, xPosition, yPosition);
        this.item = item;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(item);
    }
}
