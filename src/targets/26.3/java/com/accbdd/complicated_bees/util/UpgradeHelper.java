package com.accbdd.complicated_bees.util;

import com.accbdd.complicated_bees.item.UpgradeItem;
import com.accbdd.complicated_bees.port.ItemAccess;

public class UpgradeHelper {
    public static float getSpeedMod(ItemAccess upgradeItems) {
        float mod = 1f;
        for (int i = 0; i < upgradeItems.getSlots(); i++) {
            if (upgradeItems.getStackInSlot(i).getItem() instanceof UpgradeItem upgrade) {
                mod *= upgrade.getSpeedMod();
            }
        }
        return mod;
    }

    public static float getEfficiencyMod(ItemAccess upgradeItems) {
        float mod = 1f;
        for (int i = 0; i < upgradeItems.getSlots(); i++) {
            if (upgradeItems.getStackInSlot(i).getItem() instanceof UpgradeItem upgrade) {
                mod *= upgrade.getEfficiencyMod();
            }
        }
        return mod;
    }

    public static float getOutputMod(ItemAccess upgradeItems) {
        float mod = 1f;
        for (int i = 0; i < upgradeItems.getSlots(); i++) {
            if (upgradeItems.getStackInSlot(i).getItem() instanceof UpgradeItem upgrade) {
                mod *= upgrade.getOutputMod();
            }
        }
        return mod;
    }
}
