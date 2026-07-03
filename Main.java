import bank.*;

import java.util.concurrent.*;

/**
 * Q4: Main Demo — Threads, Concurrency & Synchronization
 */
public class Main {

    public static void main(String[] args) throws Exception {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║  QUESTION 4: Threads, Concurrency & Synchronization        ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        // ============================================
        // Q4(a): Runnable — DepositTask
        // ============================================
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("Q4(a): Runnable — Concurrent Deposit Tasks");
        System.out.println("═══════════════════════════════════════════════════════════════");

        // Create a shared account (using Q1's Account for demo)
        // We'll use SynchronizedAccount for thread safety
        SynchronizedAccount sharedAccount = new SynchronizedAccount("SHARED-001", 0.0);

        System.out.println("Initial balance: UGX " + sharedAccount.getBalance());

        // Create deposit tasks
        DepositTask task1 = new DepositTask(new AccountWrapper(sharedAccount), 1000.0, 50);
        DepositTask task2 = new DepositTask(new AccountWrapper(sharedAccount), 2000.0, 25);

        // Run with raw threads
        Thread thread1 = new Thread(task1, "Teller-A");
        Thread thread2 = new Thread(task2, "Teller-B");

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println("\nExpected final balance: UGX " + (50 * 1000 + 25 * 2000));
        System.out.println("Actual final balance:   UGX " + sharedAccount.getBalance());
        System.out.println("Match: " + (sharedAccount.getBalance() == (50 * 1000 + 25 * 2000)));

        // ============================================
        // Q4(b): Race Condition Demo (UNSAFE vs SAFE)
        // ============================================
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("Q4(b): Race Condition — UNSAFE vs SYNCHRONIZED");
        System.out.println("═══════════════════════════════════════════════════════════════");

        // UNSAFE account (no synchronization)
        UnsafeAccount unsafeAcc = new UnsafeAccount("UNSAFE", 0.0);

        System.out.println("\n--- UNSAFE Account (no synchronization) ---");
        Thread[] unsafeThreads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            unsafeThreads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    unsafeAcc.deposit(10);
                }
            });
            unsafeThreads[i].start();
        }
        for (Thread t : unsafeThreads) t.join();
        System.out.println("Expected: UGX 10,000 (10 threads x 100 deposits x 10)");
        System.out.println("Actual:   UGX " + unsafeAcc.getBalance() + " ← RACE CONDITION!");

        // SAFE account (with synchronization)
        SynchronizedAccount safeAcc = new SynchronizedAccount("SAFE", 0.0);

        System.out.println("\n--- SAFE Account (synchronized methods) ---");
        Thread[] safeThreads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            safeThreads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    safeAcc.deposit(10);
                }
            });
            safeThreads[i].start();
        }
        for (Thread t : safeThreads) t.join();
        System.out.println("Expected: UGX 10,000");
        System.out.println("Actual:   UGX " + safeAcc.getBalance() + " ← CORRECT!");

        // ============================================
        // Q4(c): Thread-safe Singleton
        // ============================================
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("Q4(c): Thread-Safe Singleton — Double-Checked Locking");
        System.out.println("═══════════════════════════════════════════════════════════════");

        // Test singleton from multiple threads
        Thread[] singletonThreads = new Thread[5];
        ThreadSafeConfig[] configs = new ThreadSafeConfig[5];

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            singletonThreads[i] = new Thread(() -> {
                configs[idx] = ThreadSafeConfig.getInstance();
                System.out.println("Thread " + idx + " got instance: " + configs[idx].hashCode());
            });
            singletonThreads[i].start();
        }
        for (Thread t : singletonThreads) t.join();

        // Verify all same instance
        boolean allSame = true;
        for (int i = 1; i < 5; i++) {
            if (configs[i] != configs[0]) allSame = false;
        }
        System.out.println("\nAll threads got same instance? " + allSame);
        System.out.println("Instance hash: " + configs[0].hashCode());
        System.out.println("DB URL: " + configs[0].getDbUrl());

        // ============================================
        // Q4(d): ExecutorService — Thread Pool
        // ============================================
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("Q4(d): ExecutorService — Thread Pool");
        System.out.println("═══════════════════════════════════════════════════════════════");

        SynchronizedAccount poolAccount = new SynchronizedAccount("POOL-001", 0.0);
        BankThreadPool pool = new BankThreadPool(4);  // 4 threads in pool

        System.out.println("\nSubmitting 20 deposit tasks to pool of 4 threads...");

        for (int i = 0; i < 20; i++) {
            final int taskNum = i;
            pool.submitTask(() -> {
                String threadName = Thread.currentThread().getName();
                poolAccount.deposit(500);
                System.out.println("Task " + taskNum + " executed by " + threadName + 
                                   " | Balance: UGX " + poolAccount.getBalance());
            });
        }

        pool.shutdown();
        while (!pool.isShutdown()) {
            Thread.sleep(100);
        }

        System.out.println("\nPool shutdown complete.");
        System.out.println("Expected balance: UGX 10,000 (20 tasks x 500)");
        System.out.println("Actual balance:   UGX " + poolAccount.getBalance());

        // Callable and Future demo
        System.out.println("\n--- Callable & Future Demo ---");
        BankThreadPool pool2 = new BankThreadPool(2);

        Future<Double> future1 = pool2.submitDepositTask(() -> {
            Thread.sleep(500);
            return 1500.0;
        });

        Future<Double> future2 = pool2.submitDepositTask(() -> {
            Thread.sleep(300);
            return 2500.0;
        });

        System.out.println("Future1 result: UGX " + future1.get());
        System.out.println("Future2 result: UGX " + future2.get());

        pool2.shutdown();

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║  DEMO COMPLETE                                             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
}

/**
 * Wrapper to make SynchronizedAccount compatible with DepositTask (which expects Account).
 * This is just for demo purposes.
 */
class AccountWrapper extends bank.Account {
    private final bank.SynchronizedAccount syncAcc;

    public AccountWrapper(bank.SynchronizedAccount syncAcc) {
        super(syncAcc.getAccountNumber());
        this.syncAcc = syncAcc;
    }

    @Override
    public void withdraw(double amount) {
        syncAcc.withdraw(amount);
    }

    @Override
    public void deposit(double amount) {
        syncAcc.deposit(amount);
    }

    @Override
    public double getBalance() {
        return syncAcc.getBalance();
    }
}

/**
 * UNSAFE account for demonstrating race conditions.
 */
class UnsafeAccount {
    private String accountNumber;
    private double balance;

    public UnsafeAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    // NO synchronized keyword — race condition will occur!
    public void deposit(double amount) {
        if (amount > 0) {
            double newBalance = balance + amount;
            try { Thread.sleep(1); } catch (InterruptedException e) {}
            balance = newBalance;
        }
    }

    public double getBalance() {
        return balance;
    }
}
