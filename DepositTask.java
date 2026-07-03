package bank;

/**
 * Q4(a): Runnable implementation for concurrent deposits.
 * 
 * Implements Runnable interface — can be executed by Thread or ExecutorService.
 */
public class DepositTask implements Runnable {

    private final Account account;
    private final double amount;
    private final int repetitions;

    public DepositTask(Account account, double amount, int repetitions) {
        this.account = account;
        this.amount = amount;
        this.repetitions = repetitions;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[" + threadName + "] Starting deposit task: " + repetitions + " x UGX " + amount);

        for (int i = 0; i < repetitions; i++) {
            account.deposit(amount);

            // Small delay to simulate real-world processing
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + threadName + "] Interrupted!");
                return;
            }
        }

        System.out.println("[" + threadName + "] Completed deposit task. Final balance: UGX " + account.getBalance());
    }
}
