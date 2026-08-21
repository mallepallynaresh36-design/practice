package com.ecom.app.service;

import com.ecom.app.model.Product;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ProductServiceTest {

    private final ProductService service = new ProductService();

    @Test
    public void getAllProducts_returnsNonEmptyCatalog() {
        assertFalse(service.getAllProducts().isEmpty());
    }

    @Test
    public void getProductById_validId_returnsProduct() {
        Optional<Product> product = service.getProductById(1);
        assertTrue(product.isPresent());
        assertEquals("Wireless Headphones", product.get().getName());
    }

    @Test
    public void getProductById_invalidId_returnsEmpty() {
        Optional<Product> product = service.getProductById(999);
        assertFalse(product.isPresent());
    }

    @Test
    public void calculateCartTotal_sumsCorrectly() {
        Map<Integer, Integer> cart = new HashMap<>();
        cart.put(1, 2); // 2 x 2999.00 = 5998.00
        cart.put(2, 1); // 1 x 1999.00 = 1999.00

        BigDecimal total = service.calculateCartTotal(cart);
        assertEquals(0, new BigDecimal("7997.00").compareTo(total));
    }

    @Test
    public void calculateCartTotal_emptyCart_returnsZero() {
        BigDecimal total = service.calculateCartTotal(new HashMap<>());
        assertEquals(0, BigDecimal.ZERO.compareTo(total));
    }
}
