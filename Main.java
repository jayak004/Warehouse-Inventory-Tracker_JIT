import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {
        // Setup manager, persistence, and alert service
        WarehouseManager manager = new WarehouseManager();
        PersistenceService pers = new PersistenceService("warehouse_data");
        AlertService alertConsole = new AlertConsoleService();

        // Create warehouses (support multiple warehouses)
        Warehouse main = new Warehouse("WH1", "Main Warehouse");
        main.registerObserver(alertConsole);
        manager.addWarehouse(main);

        // load persisted state if any
        pers.loadWarehouseInto(main);

        // Example Workflow from problem statement:
        // Add new product Laptop with threshold 5
        Product laptop = new Product("P100", "Laptop", 0, 5);
        main.addProduct(laptop);
        System.out.println("Added: " + laptop);

        // Receive a shipment of 10 units (total becomes 10)
        int afterReceive = main.receiveShipment("P100", 10);
        System.out.println("After receiving 10 units: qty=" + afterReceive);

        // Fulfill 6 orders (remaining should be 4) — should trigger alert
        int afterFulfill = main.fulfillOrder("P100", 6);
        System.out.println("After fulfilling 6 orders: qty=" + afterFulfill);

        // Persistence: save current state
        pers.saveWarehouse(main);

        // Bonus: Multithreading demonstration (simultaneous updates)
        // We'll create multiple threads trying to fulfill and receive concurrently.
        System.out.println("\nStarting multithreaded simulation...");

        ExecutorService ex = Executors.newFixedThreadPool(4);

        // Thread 1: receive 20 units
        ex.submit(() -> {
            try {
                int q = main.receiveShipment("P100", 20);
                System.out.println("[Thread-Receive] new qty=" + q);
            } catch (Exception e) {
                System.err.println("[Thread-Receive] " + e.getMessage());
            }
        });

        // Thread 2: fulfill 15 orders
        ex.submit(() -> {
            try {
                int q = main.fulfillOrder("P100", 15);
                System.out.println("[Thread-Fulfill-1] new qty=" + q);
            } catch (Exception e) {
                System.err.println("[Thread-Fulfill-1] " + e.getMessage());
            }
        });

        // Thread 3: fulfill 10 orders
        ex.submit(() -> {
            try {
                int q = main.fulfillOrder("P100", 10);
                System.out.println("[Thread-Fulfill-2] new qty=" + q);
            } catch (Exception e) {
                System.err.println("[Thread-Fulfill-2] " + e.getMessage());
            }
        });

        // Thread 4: try to fulfill 100 orders (should get InsufficientStockException eventually)
        ex.submit(() -> {
            try {
                int q = main.fulfillOrder("P100", 100);
                System.out.println("[Thread-Fulfill-3] new qty=" + q);
            } catch (Exception e) {
                System.err.println("[Thread-Fulfill-3] " + e.getMessage());
            }
        });

        ex.shutdown();
        ex.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("\nFinal product state: " + main.getProduct("P100"));

        // save final state
        pers.saveWarehouse(main);
    }
}
