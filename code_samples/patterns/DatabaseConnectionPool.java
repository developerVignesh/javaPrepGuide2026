package interview_guide.code_samples.patterns;

/**
 * SINGLETON PATTERN: Bill Pugh Implementation
 * Why: Thread-safe without synchronization overhead, lazy initialization.
 */
public class DatabaseConnectionPool {

    // 1. Private constructor to prevent instantiation
    private DatabaseConnectionPool() {
        System.out.println("Initializing expensive connection pool...");
    }

    // 2. Static Inner 'Holder' class
    // Loaded only when getInstance() is called
    private static class Holder {
        private static final DatabaseConnectionPool INSTANCE = new DatabaseConnectionPool();
    }

    // 3. Global Access Point
    public static DatabaseConnectionPool getInstance() {
        return Holder.INSTANCE;
    }

    public void executeQuery(String sql) {
        System.out.println("Executing: " + sql);
    }
}

class Main {
    public static void main(String[] args) {
        // Obtains the same instance across threads
        DatabaseConnectionPool pool1 = DatabaseConnectionPool.getInstance();
        DatabaseConnectionPool pool2 = DatabaseConnectionPool.getInstance();

        System.out.println("Are both instances same? " + (pool1 == pool2));
        pool1.executeQuery("SELECT * FROM users");
    }
}
