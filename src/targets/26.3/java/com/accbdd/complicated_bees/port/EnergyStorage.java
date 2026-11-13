package com.accbdd.complicated_bees.port;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/** Retains the bee machines' integer save field, capacities and transfer limits. */
public class EnergyStorage implements EnergyAccess {
    protected int energy, capacity, maxReceive, maxExtract;
    public EnergyStorage(int capacity) { this(capacity, capacity); }
    public EnergyStorage(int capacity, int maxTransfer) { this(capacity, maxTransfer, maxTransfer); }
    public EnergyStorage(int capacity, int maxReceive, int maxExtract) { this(capacity, maxReceive, maxExtract, 0); }
    public EnergyStorage(int capacity, int maxReceive, int maxExtract, int energy) {
        this.capacity = capacity; this.maxReceive = maxReceive; this.maxExtract = maxExtract;
        this.energy = Math.clamp(energy, 0, capacity);
    }
    public void restoreStored(int amount) { energy = Math.clamp(amount, 0, capacity); }
    public int receiveEnergy(int amount, boolean simulate) {
        int moved = Math.max(0, Math.min(Math.min(amount, maxReceive), capacity - energy));
        if (!simulate) energy += moved;
        return moved;
    }
    public int extractEnergy(int amount, boolean simulate) {
        int moved = Math.max(0, Math.min(Math.min(amount, maxExtract), energy));
        if (!simulate) energy -= moved;
        return moved;
    }
    public int getEnergyStored() { return energy; }
    public int getMaxEnergyStored() { return capacity; }
    public boolean canReceive() { return maxReceive > 0; }
    public boolean canExtract() { return maxExtract > 0; }
    public Tag serializeNBT(HolderLookup.Provider registries) { return IntTag.valueOf(energy); }
    public void deserializeNBT(HolderLookup.Provider registries, Tag tag) {
        restoreStored(tag instanceof NumericTag number ? number.intValue() : 0);
    }
}
