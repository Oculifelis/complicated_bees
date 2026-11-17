package com.accbdd.complicated_bees.block.entity;


import com.accbdd.complicated_bees.port.EnergyAccess;

public class AdaptedEnergyStorage implements EnergyAccess {
    public EnergyAccess getInternalStorage() { return storage; }

    private final EnergyAccess storage;

    public AdaptedEnergyStorage(EnergyAccess storage) {
        this.storage = storage;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return storage.receiveEnergy(maxReceive, simulate);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return storage.extractEnergy(maxExtract, simulate);
    }

    @Override
    public int getEnergyStored() {
        return storage.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
        return storage.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
        return storage.canExtract();
    }

    @Override
    public boolean canReceive() {
        return storage.canReceive();
    }
}
