package com.inventory.service;

import com.inventory.exception.OutOfStockException;
import com.inventory.model.Category;
import com.inventory.model.Item;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.DatabaseConnection;
import com.inventory.repository.DatabaseQuery;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Business rules live here (validation, stock checks, searching, sorting).
 */
public class InventoryService {

    private final InventoryRepository repository;
    private final SearchSuggestion suggestion = new SearchSuggestion();

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }
    public List<Category> getAllCategories() {
        try {
            DatabaseQuery dbQuery = new DatabaseQuery();
            return repository.loadCategoriesFromDatabase();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load categories from database: " + e.getMessage(), e);
        }
    }

    public Item addItem(String name, int quantity, double price, Category category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        Item item = new Item(repository.generateId(), name.trim(), quantity, price, category);
        repository.save(item);
        return item;
    }

    public void addStock(int id, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        Item item = getItemOrThrow(id);
        item.setQuantity(item.getQuantity() + amount);
    }

    public void removeStock(int id, int amount) throws OutOfStockException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        Item item = getItemOrThrow(id);
        if (amount > item.getQuantity()) {
            throw new OutOfStockException("Only " + item.getQuantity()
                    + " of '" + item.getName() + "' in stock.");
        }
        item.setQuantity(item.getQuantity() - amount);
    }

    public void deletefromDatabase(int id) {
        try {
            repository.deleteFromDatabase(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete item from database: " + e.getMessage(), e);
        }
    }

    public List<Item> getAllItems() {
        return repository.findAll();
    }

    public List<Item> getSortedItems(ItemSorter.SortBy sortBy) {
        return ItemSorter.sort(repository.findAll(), sortBy);
    }

    public List<Item> searchItems(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Keyword cannot be empty.");
        }
        return suggestion.suggestItems(repository.findAll(), keyword, Integer.MAX_VALUE);
    }

    public List<Item> getLowStockItems(int threshold) {
        List<Item> results = new ArrayList<>();
        for (Item item : repository.findAll()) {
            if (item.getQuantity() <= threshold) {
                results.add(item);
            }
        }
        return results;
    }

    // preload all data from the database into the repository
    public void loadFromDatabase() throws IOException {
        DatabaseQuery dbQuery = new DatabaseQuery();
        try {
            List<Item> items = dbQuery.getAll();
            for (Item item : items) {
                repository.save(item);
            }
        } catch (Exception e) {
            throw new IOException("Failed to load items from database: " + e.getMessage(), e);
        }
    }

    public void saveToDatabase() throws IOException {
        DatabaseQuery dbQuery = new DatabaseQuery();
        try {
            for (Item item : repository.findAll()) {
                dbQuery.savetoDatabase(item);
            }
        } catch (Exception e) {
            throw new IOException("Failed to save item to database: " + e.getMessage(), e);
        }
    }

    private Item getItemOrThrow(int id) {
        Item item = repository.findById(id);
        if (item == null) {
            throw new IllegalArgumentException("No item with id " + id);
        }
        return item;
    }

    public class autoSave {
        // after 5 sec save to the database so user dont lose data when app crash
        InventoryService service = new InventoryService(new InventoryRepository());
        public void startAutoSave() {
            Thread autoSaveThread = new Thread(() -> {
                while (true) {
                    try {
                        Thread.sleep(5000); // Sleep for 5 seconds
                        service.saveToDatabase();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // Restore interrupted status
                        break; // Exit the loop if interrupted
                    } catch (IOException e) {
                        System.err.println("Error saving to database: " + e.getMessage());  
        }
                }
            });
            autoSaveThread.start();
        }
    }
}
