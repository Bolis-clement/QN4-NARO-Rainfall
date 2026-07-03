package bank;

/**
 * Q4(b): Thread-safe Account using synchronization.
 * 
 * Without synchronization, concurrent deposits/withdrawals cause
 * race conditions and incorrect balances.
 * 
 * SOLUTION: Use 'synchronized' keyword on methods or blocks.
 */
public class SynchronizedAccount {

    private final String accountNumber;
    private double balance;
    private final Object lock = new Object();

    public SynchronizedAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    /**
     * Synchronized method: only one thread can execute at a time.
     * Prevents race conditions on balance updates.
     */
    public synchronized void deposit(double amount) {
        if (amount > 0) {
            double newBalance = balance + amount;
            // Simulate some processing time to expose race conditions
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            balance = newBalance;
        }
    }

    /**
     * Synchronized method for withdrawal.
     */
    public synchronized boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Synchronized block using explicit lock object.
     * More flexible than synchronized method (can lock on different objects).
     */
    public void transferTo(SynchronizedAccount other, double amount) {
        synchronized (lock) {
            if (withdraw(amount)) {
                other.deposit(amount);
                System.out.println("Transferred UGX " + amount + " from " + accountNumber + " to " + other.accountNumber);
            }
        }
    }

    public synchronized double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
