package bank;

/**
 * Q4(c): Thread-safe Singleton with double-checked locking.
 * 
 * This is the SAME GatewayConfig from Question 5, but placed here
 * for completeness of the concurrency topic.
 * 
 * WHY volatile is critical:
 * Without volatile, Thread A might see a partially constructed instance
 * (half-written fields) because of instruction reordering by the JVM.
 * 
 * volatile ensures:
 * 1. Visibility: All threads see the most recent value
 * 2. Happens-before: Write to volatile happens before subsequent reads
 */
public final class ThreadSafeConfig {

    // volatile prevents instruction reordering and ensures visibility
    private static volatile ThreadSafeConfig instance;

    private final String dbUrl;
    private final int maxConnections;

    private ThreadSafeConfig() {
        this.dbUrl = "jdbc:mysql://localhost:3306/bank";
        this.maxConnections = 100;
    }

    /**
     * Double-checked locking: check twice before creating.
     * First check (no lock) avoids synchronization overhead after creation.
     * Second check (with lock) prevents multiple threads creating instances.
     */
    public static ThreadSafeConfig getInstance() {
        if (instance == null) {                          // First check (no lock)
            synchronized (ThreadSafeConfig.class) {       // Class-level lock
                if (instance == null) {                  // Second check (with lock)
                    instance = new ThreadSafeConfig();   // Lazy instantiation
                }
            }
        }
        return instance;
    }

    public String getDbUrl() { return dbUrl; }
    public int getMaxConnections() { return maxConnections; }
}
