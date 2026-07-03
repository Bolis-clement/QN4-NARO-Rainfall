package bank;

import java.util.concurrent.*;

/**
 * Q4(d): Thread Pool using ExecutorService.
 * 
 * Benefits over creating raw Threads:
 * 1. Reuses threads — avoids creation overhead
 * 2. Limits concurrent threads — prevents resource exhaustion
 * 3. Easy shutdown and lifecycle management
 * 4. Returns Future objects for result tracking
 */
public class BankThreadPool {

    private final ExecutorService executor;

    public BankThreadPool(int poolSize) {
        // Fixed thread pool: exactly poolSize threads
        this.executor = Executors.newFixedThreadPool(poolSize);
    }

    /**
     * Submit a Runnable task for execution.
     */
    public void submitTask(Runnable task) {
        executor.submit(task);
    }

    /**
     * Submit a Callable task and get Future result.
     */
    public Future<Double> submitDepositTask(Callable<Double> task) {
        return executor.submit(task);
    }

    /**
     * Graceful shutdown: wait for tasks to complete.
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }

    /**
     * Check if shutdown is complete.
     */
    public boolean isShutdown() {
        return executor.isShutdown();
    }
}
