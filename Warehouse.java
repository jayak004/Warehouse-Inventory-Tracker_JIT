import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Warehouse {
    private final String id;
    private final String name;

    // product id -> Product
    private final ConcurrentHashMap<String, Product> products = new ConcurrentHashMap<>();

    // observers (thread-safe)
    private final List<AlertService> observers = new CopyOnWriteArrayList<>();

    public Warehouse(String id, String name) {
        if (id == null || id.isEmpty()) throw new IllegalArgumentException("warehouse id required");
        this.id = id;
        this.name = name == null ? id : name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    // Observer operations
    public void registerObserver(AlertService observer) {
        if (observer != null) observers.add(observer);
    }

    public void unregisterObserver(AlertService observer) {
        observers.remove(observer);
    }

    private void notifyLowStock(Product product) {
        for (AlertService o : observers) {
            try {
                o.onLowStock(id, product);
            } catch (Exception e) {
                System.err.println("Observer error: " + e.getMessage());
            }
        }
    }

    // Inventory operations
    public void addProduct(Product product) {
        if (product == null) throw new IllegalArgumentException("product null");
        products.put(product.getId(), product);
    }

    public Product getProduct(String productId) throws ProductNotFoundException {
        Product p = products.get(productId);
        if (p == null) throw new ProductNotFoundException("Product " + productId + " not found in warehouse " + id);
        return p;
    }

    public Collection<Product> listProducts() {
        return Collections.unmodifiableCollection(products.values());
    }

    /** Receive shipment — increments quantity and returns new quantity. */
    public int receiveShipment(String productId, int amount) throws ProductNotFoundException {
        Product p = getProduct(productId);
        int newQty = p.increase(amount);
        // No alert on restock; but you could notify if wanted.
        return newQty;
    }

    /** Fulfill order — decrements quantity and triggers low-stock notifications if below threshold. */
    public int fulfillOrder(String productId, int amount) throws ProductNotFoundException, InsufficientStockException {
        Product p = getProduct(productId);
        int newQty = p.decrease(amount);
        if (newQty < p.getReorderThreshold()) {
            notifyLowStock(p);
        }
        return newQty;
    }

    /** For persistence: export all products lines */
    public List<String> exportLines() {
        List<String> lines = new ArrayList<>();
        for (Product p : products.values()) {
            lines.add(p.toLine());
        }
        return lines;
    }

    /** For persistence import */
    public void importProduct(Product p) {
        if (p != null) products.put(p.getId(), p);
    }

    @Override
    public String toString() {
        return String.format("Warehouse{id='%s', name='%s', products=%d}", id, name, products.size());
    }
}
