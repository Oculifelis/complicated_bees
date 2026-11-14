package com.accbdd.complicated_bees.item;

import com.accbdd.complicated_bees.bees.MachineModifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class UpgradeItem extends Item {
    private final MachineModifier modifier;

    public UpgradeItem(Properties prop, MachineModifier modifier) {
        super(prop);
        this.modifier = modifier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        getModifier().().forEach(tooltipComponents);
    }

    public float getSpeedMod() {
        return getModifier().();
    }

    public float getEfficiencyMod() {
        return getModifier().();
    }

    public float getOutputMod() {
        return getModifier().();
    }

    public float getProcessingMod() {
        return getModifier().();
    }

    /** The datapack value from the upgrade_modifier data map, or the registered default. */
    @SuppressWarnings("deprecation")
    public MachineModifier getModifier() {
        MachineModifier data = builtInRegistryHolder().getData(com.accbdd.complicated_bees.bees.ItemModifierMaps.UPGRADE);
        return data != null ? data : modifier;
    }
}
