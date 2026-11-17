package com.accbdd.complicated_bees.screen.slot;

import net.minecraft.world.item.ItemStack;
import com.accbdd.complicated_bees.port.ItemAccess;
import com.accbdd.complicated_bees.port.MachineSlot;

public class OutputSlot extends MachineSlot {
    public OutputSlot(ItemAccess itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}
