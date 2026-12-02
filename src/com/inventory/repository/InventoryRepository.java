package com.inventory.repository;

import com.inventory.model.Category;
import com.inventory.model.Item;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The ONLY class that knows how items are stored.
 * Right now it uses an in-memory map and can save/load that map as a text file.
 */

public class InventoryRepository {
    private final Map<Integer, Item> loadedItems = new LinkedHashMap<>();
    private final Map<Integer, Item> currentItems = new LinkedHashMap<>();
    private final DatabaseQuery databaseQuery = new DatabaseQuery();
    private int nextId = 1;

    public int generateId() {
        return nextId++;
    }

    public void save(Item item) {
        currentItems.put(item.getId(), item);
    }

    public Item findById(int id) {
        return currentItems.get(id); // returns null if not found
    }

    public Item copyOf(Item item) {
        return new Item(item.getId(), item.getName(), item.getQuantity(), item.getPrice(), item.getCategory());
    }

    public List<Item> findAll() {
        return new ArrayList<>(currentItems.values());
    }

    public void loadFromDatabase() throws SQLException, IOException {
        List<Item> items = databaseQuery.getAll();
        loadedItems.clear();
        currentItems.clear();
        for (Item item : items) {
            loadedItems.put(item.getId(), item);
            currentItems.put(item.getId(), copyOf(item));
            nextId = Math.max(nextId, item.getId() + 1);
        }
    }

    public List<Category> loadCategoriesFromDatabase() throws SQLException, IOException {
        return databaseQuery.getAllCategories();
        // You can store the categories in a suitable data structure if needed
    }

    public void saveToDatabase(Item item) throws SQLException, IOException {
        databaseQuery.savetoDatabase(item);
    }

    public void deleteFromDatabase(int id) throws SQLException, IOException {
        databaseQuery.removeItemFromDatabase(id);
    }

    public void synchronizeWithDatabase() throws SQLException, IOException {
        for (Item item : currentItems.values()) {
            Item baseline = loadedItems.get(item.getId());
            if (baseline == null) {
                databaseQuery.savetoDatabase(item);
        } else if (changed(baseline, item)) {
                databaseQuery.updateItemInDatabase(item);
            }
        }
        for (Integer id : new ArrayList<>(loadedItems.keySet())) {
            if (!currentItems.containsKey(id)) {
                databaseQuery.removeItemFromDatabase(id);
            }
        }
        loadFromDatabase(); // Refresh the loadedItems map after synchronization
    }

    private boolean changed(Item baseline, Item current) {
        return !baseline.getName().equals(current.getName()) ||
                baseline.getQuantity() != current.getQuantity() ||
                baseline.getPrice() != current.getPrice() ||
                baseline.getCategory().getId() != current.getCategory().getId();
                
    }

    public boolean deleteById(int id) {
        return currentItems.remove(id) != null;
    }
    // public boolean deleteById(int id) {
    // return currentItems.remove(id) != null;
    // }

    /** Writes one item per line: id|name|quantity|price|category */
    // public void saveToFile(Path path) throws IOException {
    // List<String> lines = new ArrayList<>();
    // for (Item item : currentItems.values()) {
    // lines.add(item.getId() + "|" + item.getName() + "|" + item.getQuantity()
    // + "|" + item.getPrice() + "|" + item.getCategory());
    // }
    // Files.write(path, lines);
    // }

    /**
     * Replaces the current ChangedItems with the contents of the file.
     * If the file does not exist, nothing changes.
     */
    // public void loadFromFile(Path path) throws IOException {
    // if (!Files.exists(path)) {
    // return;
    // }

    // Parse into a temporary map first, so a bad file doesn't wipe current data.
    // Map<Integer, Item> loaded = new LinkedHashMap<>();
    // int maxId = 0;
    // List<String> lines = Files.readAllLines(path);

    // for (int i = 0; i < lines.size(); i++) {
    // String line = lines.get(i).trim();
    // if (line.isEmpty()) {
    // continue;
    // }
    // String[] parts = line.split("\\|", -1);
    // if (parts.length != 5) {
    // throw new IOException("Wrong format on line " + (i + 1));
    // }
    // try {
    // // int id = Integer.parseInt(parts[0]);
    // // int quantity = Integer.parseInt(parts[2]);
    // // double price = Double.parseDouble(parts[3]);
    // // // Category category = Category(parts[4]);
    // // loaded.put(id, new Item(id, parts[1], quantity, price));
    // // maxId = Math.max(maxId, id);
    // } catch (IllegalArgumentException e) {
    // // NumberFormatException and Category.valueOf's error are both subclasses of
    // this
    // throw new IOException("Bad value on line " + (i + 1) + ": " +
    // e.getMessage());
    // }
    // }

    // ChangedItems.clear();
    // ChangedItems.putAll(loaded);
    // nextId = maxId + 1; // so new items don't reuse loaded ids
    // }
}
