package com.accbdd.complicated_bees.port;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;

/** Integer energy accounting used by the existing bee-machine logic. */
public interface EnergyAccess {
    int receiveEnergy(int amount, boolean simulate);
    int extractEnergy(int amount, boolean simulate);
    int getEnergyStored();
    int getMaxEnergyStored();
    boolean canExtract();
    boolean canReceive();

    static EnergyAccess of(EnergyHandler handler) {
        return new EnergyAccess() {
            public int getEnergyStored() { return (int)Math.min(Integer.MAX_VALUE, handler.getAmountAsLong()); }
            public int getMaxEnergyStored() { return (int)Math.min(Integer.MAX_VALUE, handler.getCapacityAsLong()); }
            public int receiveEnergy(int amount, boolean simulate) {
                if (amount <= 0) return 0;
                try (var tx = TransferScope.open()) {
                    int moved = handler.insert(amount, tx);
                    if (!simulate) tx.commit();
                    return moved;
                }
            }
            public int extractEnergy(int amount, boolean simulate) {
                if (amount <= 0) return 0;
                try (var tx = TransferScope.open()) {
                    int moved = handler.extract(amount, tx);
                    if (!simulate) tx.commit();
                    return moved;
                }
            }
            public boolean canReceive() { return receiveEnergy(1, true) > 0; }
            public boolean canExtract() { return extractEnergy(1, true) > 0; }
        };
    }
}
