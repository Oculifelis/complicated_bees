package com.accbdd.complicated_bees.block.entity;


import com.accbdd.complicated_bees.port.EnergyAccess;
import com.accbdd.complicated_bees.port.ItemAccess;

public interface ICentrifuge {
    /**
     * @return The side-agnostic item handler for this centrifuge
     */
    ItemAccess getItemHandler();

    ItemAccess getInputItemHandler();

    ItemAccess getOutputItemHandler();

    ItemAccess getUpgradeItemHandler();

    EnergyAccess getEnergyHandler();

    int getProgress();

    void setProgress(int value);

    int getMaxProgress();

    void setMaxProgress(int value);

    /**
     * @return the rf/t this centrifuge uses while active
     */
    int getActiveEnergyUsage();

    /**
     * @return the rf/t this centrifuge uses while idle
     */
    int getIdleEnergyUsage();

    /**
     * @return the rf/t this centrifuge is currently using
     */
    int getEnergyUsage();

    /**
     * @return whether this centrifuge is crafting
     */
    boolean isCrafting();

    void setActiveEnergyUsage(int value);

    void setIdleEnergyUsage(int value);

    void setEnergyUsage(int value);
}
