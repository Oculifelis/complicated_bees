package com.accbdd.complicated_bees.screen.slot;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.accbdd.complicated_bees.port.ItemAccess;
import com.accbdd.complicated_bees.port.MachineSlot;

public class TagSlot extends MachineSlot {
    private final TagKey<Item> tag;

    public TagSlot(ItemAccess itemHandler, int index, int xPosition, int yPosition, TagKey<Item> tag) {
        super(itemHandler, index, xPosition, yPosition);
        this.tag = tag;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(tag);
    }
}
