package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Keeps inventory rules in one place so the menu and tests use the same behavior. */
public class InventoryService {
    private final List<Product> products = new ArrayList<>();
    private final int lowStockThreshold;

    public InventoryService() { this(5); }

    public InventoryService(int lowStockThreshold) {
        if (lowStockThreshold < 0) throw new IllegalArgumentException("Low-stock threshold cannot be negative.");
        this.lowStockThreshold = lowStockThreshold;
    }

    public void addProduct(Product product) {
        validateProduct(product);
        if (findProduct(product.getProductId()).isPresent()) {
            throw new IllegalArgumentException("A product with ID '" + product.getProductId().trim() + "' already exists.");
        }
        products.add(product);
    }

    public List<Product> getAllProducts() { return List.copyOf(products); }

    public java.util.Optional<Product> findProduct(String productId) {
        String id = requireText(productId, "Product ID");
        return products.stream().filter(product -> product.getProductId().equalsIgnoreCase(id)).findFirst();
    }

    public Product getProduct(String productId) {
        return findProduct(productId).orElseThrow(() -> new NoSuchElementException("No product found with ID '" + productId.trim() + "'."));
    }

    public void updateProduct(String productId, String name, String category, double price, int quantity) {
        Product updated = new Product(productId, name, category, price, quantity);
        validateProduct(updated);
        Product existing = getProduct(productId);
        existing.setProductName(name.trim());
        existing.setCategory(category.trim());
        existing.setPrice(price);
        existing.setQuantity(quantity);
    }

    public void deleteProduct(String productId) {
        Product product = getProduct(productId);
        products.remove(product);
    }

    public List<Product> searchByCategory(String category) {
        String wanted = requireText(category, "Category");
        return products.stream().filter(p -> p.getCategory().equalsIgnoreCase(wanted)).toList();
    }

    public List<Product> getLowStockProducts() {
        return products.stream().filter(p -> p.getQuantity() <= lowStockThreshold).toList();
    }

    public double calculateTotalInventoryValue() {
        return products.stream().mapToDouble(p -> p.getPrice() * p.getQuantity()).sum();
    }

    public static void validateProduct(Product product) {
        if (product == null) throw new IllegalArgumentException("Product cannot be null.");
        requireText(product.getProductId(), "Product ID");
        requireText(product.getProductName(), "Product name");
        requireText(product.getCategory(), "Category");
        if (!Double.isFinite(product.getPrice()) || product.getPrice() < 0) throw new IllegalArgumentException("Price must be a finite number greater than or equal to zero.");
        if (product.getQuantity() < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
    }

    private static String requireText(String value, String label) {
        if (Objects.isNull(value) || value.trim().isEmpty()) throw new IllegalArgumentException(label + " cannot be blank.");
        return value.trim();
    }
}
