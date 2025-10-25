public interface AlertService {
    /**
     * Called when a product falls below its reorder threshold.
     * @param warehouseId ID of the warehouse
     * @param product The product object (snapshot)
     */
    void onLowStock(String warehouseId, Product product);
}
