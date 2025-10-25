import java.io.*;
import java.nio.file.*;
import java.util.List;

/**
 * Simple persistence to text files — one file per warehouse.
 * Format:
 * First line: warehouseId,warehouseName
 * Following lines: product lines (id,name,quantity,threshold)
 */
public class PersistenceService {
    private final Path dir;

    public PersistenceService(String directory) throws IOException {
        dir = Paths.get(directory);
        if (!Files.exists(dir)) Files.createDirectories(dir);
    }

    public void saveWarehouse(Warehouse w) {
        Path file = dir.resolve(w.getId() + ".inv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write(w.getId() + "," + w.getName());
            bw.newLine();
            for (String line : w.exportLines()) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save warehouse " + w.getId() + ": " + e.getMessage());
        }
    }

    public void loadWarehouseInto(Warehouse w) {
        Path file = dir.resolve(w.getId() + ".inv");
        if (!Files.exists(file)) return;
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String header = br.readLine();
            if (header == null) return;
            // skip header content verification for brevity
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    Product p = Product.fromLine(line);
                    w.importProduct(p);
                } catch (Exception ex) {
                    System.err.println("Skipping invalid line in " + file + ": " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load warehouse " + w.getId() + ": " + e.getMessage());
        }
    }
}
