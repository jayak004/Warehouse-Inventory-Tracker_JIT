import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages multiple warehouses.
 */
public class WarehouseManager {
    private final Map<String, Warehouse> warehouses = new ConcurrentHashMap<>();

    public void addWarehouse(Warehouse w) {
        warehouses.put(w.getId(), w);
    }

    public Warehouse getWarehouse(String id) throws IllegalArgumentException {
        Warehouse w = warehouses.get(id);
        if (w == null) throw new IllegalArgumentException("Warehouse not found: " + id);
        return w;
    }

    public Collection<Warehouse> listWarehouses() {
        return Collections.unmodifiableCollection(warehouses.values());
    }
}
