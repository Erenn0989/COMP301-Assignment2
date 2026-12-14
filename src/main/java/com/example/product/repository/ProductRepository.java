package com.example.product.repository;

import com.example.product.Product;

import java.util.*;

/**
 * TODO: Implement an in-memory repository containing at least seven products.
 * Include several categories and both available and unavailable products.
 *
 * After completing product.proto, import the generated Product message and
 * implement the methods below.
 */
public class ProductRepository {
    private final Map<Integer, Product> products = new HashMap<>();

    public ProductRepository() {
        add(101, "Laptop", "a", 2500.0, true, "Electronics", 4.5f);
        add(102, "Ram", "b", 450.0, true, "Electronics", 3.7f);
        add(103, "Game Of Thrones", "c", 15.0, true, "Books", 3.9f);
        add(104, "Design Patterns", "d", 80.0, false, "Books", 4.0f);
        add(105, "Desk Lamp", "e", 35.0, true, "Home", 4.2f);
        add(106, "Table", "f", 100.0, false, "Home", 4.9f);
        add(107, "Ring", "g", 20.0, true, "Accessories", 4.5f);
        add(108, "Airpods", "h", 500.0, false, "Accessories", 3.6f);
    }

    private void add(int id, String name, String description, double price, boolean available, String category, float rating) {
        Product product = Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
        products.put(id, product);
    }

    public Optional<com.example.product.Product> findById(int productId) {
        // TODO: Find and return a product by its ID.
        return Optional.ofNullable(products.get(productId));
    }

    public List<com.example.product.Product> findAll() {
        // TODO: Return all products.
        return List.copyOf(products.values());
    }

    public List<com.example.product.Product> findAvailable() {
        // TODO: Return only products whose available field is true.
        return products.values().stream().filter(Product::getAvailable).toList();
    }
}
