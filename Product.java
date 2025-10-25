import java.util.concurrent.atomic.AtomicInteger;

public class Product {
    private final String id;
    private final String name;
    private final AtomicInteger quantity;
    private final int reorderThreshold;

    public Product(String id, String name, int initialQuantity, int reorderThreshold) {
        if (id == null || id.isEmpty()) throw new IllegalArgumentException("Product id required");
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Product name required");
        if (initialQuantity < 0) throw new IllegalArgumentException("Initial quantity cannot be negative");
        if (reorderThreshold < 0) throw new IllegalArgumentException("Reorder threshold cannot be negative");

        this.id = id;
        this.name = name;
        this.quantity = new AtomicInteger(initialQuantity);
        this.reorderThreshold = reorderThreshold;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity.get(); }
    public int getReorderThreshold() { return reorderThreshold; }

    /** Increase quantity by amount (must be >0) */
    public int increase(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        return quantity.addAndGet(amount);
    }

    /** Decrease quantity by amount (must be >0) — returns new quantity or throws if insufficient) */
    public int decrease(int amount) throws InsufficientStockException {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");

        while (true) {
            int current = quantity.get();
            if (current < amount) {
                throw new InsufficientStockException("Insufficient stock for product " + id + ". Requested " + amount + ", available " + current);
            }
            int updated = current - amount;
            if (quantity.compareAndSet(current, updated)) {
                return updated;
            }
            // else retry (another thread changed it)
        }
    }

    @Override
    public String toString() {
        return String.format("Product{id='%s', name='%s', qty=%d, threshold=%d}", id, name, getQuantity(), reorderThreshold);
    }

    /** For persistence: to CSV-like line */
    public String toLine() {
        return String.join(",", id, name.replace(",", "\\,"), String.valueOf(getQuantity()), String.valueOf(reorderThreshold));
    }

    /** For persistence: parse line */
    public static Product fromLine(String line) {
        // very simple parser (commas in names escaped as \,)
        String[] parts = line.split("(?<!\\\\),", 4);
        if (parts.length < 4) throw new IllegalArgumentException("Invalid product line: " + line);
        String id = parts[0];
        String name = parts[1].replace("\\,", ",");
        int qty = Integer.parseInt(parts[2]);
        int thr = Integer.parseInt(parts[3]);
        return new Product(id, name, qty, thr);
    }
}
