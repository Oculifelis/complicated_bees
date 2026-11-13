package com.accbdd.complicated_bees.port;

import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Short native transactions for synchronous machine operations and external views. */
public final class TransferScope {
    private TransferScope() {}
    public static Transaction open() {
        return Transaction.open(Transaction.getLifecycle() == Transaction.Lifecycle.OPEN
                ? Transaction.getCurrentOpenedTransaction() : null);
    }
}
