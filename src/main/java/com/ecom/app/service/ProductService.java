package com.ecom.app.service;

import com.ecom.app.model.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory product catalog + cart calculation logic.
 * In a real system this would talk to a database / repository layer -
 * kept in-memory here so the app has zero external DB dependency and
 * is trivial to build, test, and containerize for CI/CD demo purposes.
 */
public class ProductService {

    private static final List<Product> CATALOG = new ArrayList<>();

    static {
        CATALOG.add(new Product(1, "Wireless Headphones", "Noise-cancelling over-ear headphones",
                new BigDecimal("2999.00"), "Electronics", "headphones.jpg"));
        CATALOG.add(new Product(2, "Running Shoes", "Lightweight breathable running shoes",
                new BigDecimal("1999.00"), "Footwear", "shoes.jpg"));
        CATALOG.add(new Product(3, "Smart Watch", "Fitness tracking smart watch",
                new BigDecimal("4999.00"), "Electronics", "smartwatch.jpg"));
        CATALOG.add(new Product(4, "Backpack", "Water-resistant 30L travel backpack",
                new BigDecimal("1499.00"), "Accessories", "backpack.jpg"));
        CATALOG.add(new Product(5, "Coffee Maker", "12-cup programmable coffee maker",
                new BigDecimal("2499.00"), "Home", "coffeemaker.jpg"));
    }

    public List<Product> getAllProducts() {
        return CATALOG;
    }

    public Optional<Product> getProductById(int id) {
        return CATALOG.stream().filter(p -> p.getId() == id).findFirst();
    }

    /**
     * Calculates the total price of a cart.
     * @param cart map of productId -> quantity
     */
    public BigDecimal calculateCartTotal(Map<Integer, Integer> cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Optional<Product> product = getProductById(entry.getKey());
            if (product.isPresent()) {
                BigDecimal lineTotal = product.get().getPrice().multiply(new BigDecimal(entry.getValue()));
                total = total.add(lineTotal);
            }
        }
        return total;
    }
}
