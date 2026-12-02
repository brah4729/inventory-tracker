package com.inventory.repository;

import com.inventory.model.Category;
import com.inventory.model.Item;
import java.io.IOException;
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
}
