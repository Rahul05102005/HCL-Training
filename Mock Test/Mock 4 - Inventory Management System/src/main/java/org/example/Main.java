package org.example;

import java.util.NoSuchElementException;
import java.util.Scanner;

/** Simple console menu for trying the inventory service. */
public class Main {
    private final InventoryService inventory = new InventoryService();
    private final Scanner scanner;

    public Main(Scanner scanner) { this.scanner = scanner; }

    public static void main(String[] args) { new Main(new Scanner(System.in)).run(); }

    private void run() {
        System.out.println("Welcome to the Inventory Management System");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> addProduct();
                    case "2" -> viewProducts();
                    case "3" -> searchProduct();
                    case "4" -> updateProduct();
                    case "5" -> deleteProduct();
                    case "6" -> searchCategory();
                    case "7" -> viewLowStock();
                    case "8" -> System.out.printf("Total inventory value: $%.2f%n", inventory.calculateTotalInventoryValue());
                    case "9" -> { System.out.println("Thanks for using the inventory system. Goodbye!"); running = false; }
                    default -> System.out.println("Please choose a number from 1 to 9.");
                }
            } catch (IllegalArgumentException | NoSuchElementException exception) {
                System.out.println("Could not complete that action: " + exception.getMessage());
            }
            if (running) System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("\n1. Add Product\n2. View All Products\n3. Search Product\n4. Update Product\n5. Delete Product"
                + "\n6. Search by Category\n7. View Low-Stock Products\n8. Calculate Total Inventory Value\n9. Exit");
    }

    private void addProduct() {
        Product product = promptProduct(readLine("Product ID: "));
        inventory.addProduct(product);
        System.out.println("Product added successfully.");
    }

    private Product promptProduct(String id) {
        return new Product(id, readLine("Product name: "), readLine("Category: "), readPrice(), readQuantity());
    }

    private void viewProducts() { printProducts(inventory.getAllProducts(), "No products have been added yet."); }
    private void searchProduct() { System.out.println(inventory.getProduct(readLine("Product ID to find: "))); }

    private void updateProduct() {
        String id = readLine("Product ID to update: ");
        Product values = promptProduct(id);
        inventory.updateProduct(id, values.getProductName(), values.getCategory(), values.getPrice(), values.getQuantity());
        System.out.println("Product updated successfully.");
    }

    private void deleteProduct() { inventory.deleteProduct(readLine("Product ID to delete: ")); System.out.println("Product deleted successfully."); }
    private void searchCategory() { printProducts(inventory.searchByCategory(readLine("Category: ")), "No products found in that category."); }
    private void viewLowStock() { printProducts(inventory.getLowStockProducts(), "No low-stock products. Everything looks good."); }

    private void printProducts(java.util.List<Product> products, String emptyMessage) {
        if (products.isEmpty()) System.out.println(emptyMessage);
        else products.forEach(System.out::println);
    }

    private double readPrice() {
        while (true) try { return Double.parseDouble(readLine("Price: ")); }
        catch (NumberFormatException exception) { System.out.println("Enter a valid number, for example 12.50."); }
    }

    private int readQuantity() {
        while (true) try { return Integer.parseInt(readLine("Quantity: ")); }
        catch (NumberFormatException exception) { System.out.println("Enter a whole number for quantity."); }
    }

    private String readLine(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
}
