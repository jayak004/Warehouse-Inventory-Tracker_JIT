public class AlertConsoleService implements AlertService {
    @Override
    public void onLowStock(String warehouseId, Product product) {
        System.out.printf("[ALERT] Warehouse '%s' - Low stock for %s (ID: %s) — only %d left!%n",
                warehouseId, product.getName(), product.getId(), product.getQuantity());
    }
}
