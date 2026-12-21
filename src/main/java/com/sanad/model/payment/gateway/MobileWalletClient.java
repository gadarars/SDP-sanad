package com.sanad.model.payment.gateway;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ADAPTER PATTERN (Adaptee): a simulated mobile wallet with its own API, which the app cannot change.
 * It counts money in whole piastres, returns numeric transaction ids and reports problems by throwing
 * WalletException. There is no real wallet: any 11-digit number starting 01 works with any 4-digit PIN, and each
 * wallet starts with EGP 5,000, kept only while the app runs.
 */
public class MobileWalletClient {
    private static final int STARTING_BALANCE = 500_000;

    private final Map<String, Integer> balances = new HashMap<>();
    private final Map<Long, Transfer> transfers = new HashMap<>();
    private final Set<Long> reversed = new HashSet<>();
    private final AtomicLong lastId = new AtomicLong(System.currentTimeMillis() % 100_000_000);

    /** Why the wallet refused a transfer. */
    public static class WalletException extends Exception {
        public WalletException(String message) {
            super(message);
        }
    }

    private record Transfer(String walletNumber, int amount) {
    }

    /** Moves {@code amountInPiastres} out of the wallet and returns the transaction id. */
    public synchronized long transfer(String walletNumber, String pin, int amountInPiastres) throws WalletException {
        if (walletNumber == null || !walletNumber.matches("01\\d{9}")) throw new WalletException("Unknown wallet number");
        if (pin == null || !pin.matches("\\d{4}")) throw new WalletException("Wrong wallet PIN");
        if (amountInPiastres <= 0) throw new WalletException("Invalid amount");
        int balance = balances.getOrDefault(walletNumber, STARTING_BALANCE);
        if (amountInPiastres > balance) throw new WalletException("Wallet balance is too low");
        balances.put(walletNumber, balance - amountInPiastres);
        long id = lastId.incrementAndGet();
        transfers.put(id, new Transfer(walletNumber, amountInPiastres));
        return id;
    }

    /** Puts a transfer's money back in its wallet and returns the reversal's transaction id. */
    public synchronized long reverse(long transactionId) throws WalletException {
        if (!reversed.add(transactionId)) throw new WalletException("Transfer already reversed");
        Transfer t = transfers.get(transactionId);
        if (t != null) balances.merge(t.walletNumber(), t.amount(), Integer::sum);
        return lastId.incrementAndGet();
    }
}
