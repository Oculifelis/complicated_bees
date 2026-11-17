package com.accbdd.complicated_bees.block.entity;


import com.accbdd.complicated_bees.port.EnergyAccess;

/**
 * Combines multiple IEnergyStorages into one interface
 */
public class CombinedEnergyStorage implements EnergyAccess {
    public EnergyAccess[] getInternalStorages() { return storages.clone(); }
    private final EnergyAccess[] storages;

    public CombinedEnergyStorage(EnergyAccess... storages) {
        this.storages = storages;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int toInsert = maxReceive;
        for (EnergyAccess storage : storages) {
            if (maxReceive <= 0)
                break;
            maxReceive -= storage.receiveEnergy(maxReceive, simulate);;
        }
        return toInsert - maxReceive;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = maxExtract;
        for (EnergyAccess storage : storages) {
            if (maxExtract <= 0)
                break;
            maxExtract -= storage.extractEnergy(maxExtract, simulate);
        }
        return extracted - maxExtract;
    }

    @Override
    public int getEnergyStored() {
        int stored = 0;
        for (EnergyAccess storage : storages) {
            stored += storage.getEnergyStored();
        }
        return stored;
    }

    @Override
    public int getMaxEnergyStored() {
        int maxStored = 0;
        for (EnergyAccess storage : storages) {
            maxStored += storage.getMaxEnergyStored();
        }
        return maxStored;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return false;
    }
}
