package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {
    private InventoryService inventory;

    @BeforeEach
    void setUp() { inventory = new InventoryService(5); }

    private Product sample(String id, String category, double price, int quantity) {
        return new Product(id, "Product " + id, category, price, quantity);
    }

    @Test void addsAndViewsProducts() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        assertEquals(1, inventory.getAllProducts().size());
        assertEquals("P1", inventory.getAllProducts().getFirst().getProductId());
    }

    @Test void searchesByIdWithoutCaseSensitivity() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        assertEquals("P1", inventory.getProduct("p1").getProductId());
    }

    @Test void rejectsDuplicateIds() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        assertThrows(IllegalArgumentException.class, () -> inventory.addProduct(sample("p1", "Games", 5, 1)));
    }

    @Test void updatesProductDetails() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        inventory.updateProduct("P1", "New name", "Gifts", 12.5, 8);
        Product updated = inventory.getProduct("P1");
        assertAll(() -> assertEquals("New name", updated.getProductName()), () -> assertEquals("Gifts", updated.getCategory()),
                () -> assertEquals(12.5, updated.getPrice()), () -> assertEquals(8, updated.getQuantity()));
    }

    @Test void deletesProduct() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        inventory.deleteProduct("P1");
        assertTrue(inventory.getAllProducts().isEmpty());
        assertThrows(NoSuchElementException.class, () -> inventory.getProduct("P1"));
    }

    @Test void searchesCategoryIgnoringCase() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        inventory.addProduct(sample("P2", "Games", 15, 4));
        assertEquals(1, inventory.searchByCategory("books").size());
    }

    @Test void identifiesLowStockAtOrBelowThreshold() {
        inventory.addProduct(sample("P1", "Books", 10, 5));
        inventory.addProduct(sample("P2", "Books", 10, 6));
        assertEquals("P1", inventory.getLowStockProducts().getFirst().getProductId());
    }

    @Test void calculatesInventoryValue() {
        inventory.addProduct(sample("P1", "Books", 10, 3));
        inventory.addProduct(sample("P2", "Games", 2.5, 4));
        assertEquals(40.0, inventory.calculateTotalInventoryValue(), 0.0001);
    }

    @Test void rejectsInvalidProductDetails() {
        assertThrows(IllegalArgumentException.class, () -> inventory.addProduct(sample("P1", "Books", -1, 3)));
        assertThrows(IllegalArgumentException.class, () -> inventory.addProduct(sample("P2", "Books", 1, -3)));
        assertThrows(IllegalArgumentException.class, () -> inventory.addProduct(new Product(" ", "Name", "Books", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> inventory.addProduct(null));
    }
}
