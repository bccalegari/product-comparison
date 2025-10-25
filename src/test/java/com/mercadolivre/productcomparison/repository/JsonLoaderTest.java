package com.mercadolivre.productcomparison.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercadolivre.productcomparison.exception.InvalidJsonException;
import com.mercadolivre.productcomparison.exception.JsonNotExistsException;
import com.mercadolivre.productcomparison.model.Product;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class JsonLoaderTest {
    private final JsonLoader<Product> jsonLoader = new JsonLoader<>(new ObjectMapper());
    private final String jsonPath = "test-products.json";
    private final String invalidJsonPath = "invalid-products.json";

    @Test
    void shouldLoadProductsFromJsonWhenJsonIsValid() {
        try (Stream<Product> productStream = jsonLoader.execute(jsonPath, Product.class)) {
            var products = productStream.toList();
            assertEquals(2, products.size());

            var firstProduct = products.getFirst();
            assertEquals("1", firstProduct.id());
            assertEquals("Product 1", firstProduct.name());
            assertEquals("https://example.com/images/product1.jpg", firstProduct.imageUrl());
            assertEquals("Product 1", firstProduct.description());
            assertEquals(49.90, firstProduct.price());
            assertEquals(4.2, firstProduct.rating());
            assertEquals(Map.of("color", "Black"), firstProduct.specifications());

            var secondProduct = products.get(1);
            assertEquals("2", secondProduct.id());
            assertEquals("Product 2", secondProduct.name());
            assertEquals("https://example.com/images/product2.jpg", secondProduct.imageUrl());
            assertEquals("Product 2", secondProduct.description());
            assertEquals(89.50, secondProduct.price());
            assertEquals(4.0, secondProduct.rating());
            assertEquals(Map.of("color", "Blue"), secondProduct.specifications());
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    void shouldThrowInvalidJsonExceptionWhenJsonIsInvalid() {
        assertThrows(InvalidJsonException.class, () -> {
            try (Stream<Product> productStream = jsonLoader.execute(invalidJsonPath, Product.class)) {
                productStream.toList();
            }
        });
    }

    @Test
    void shouldThrowJsonNotExistsExceptionWhenJsonPathIsInvalid() {
        assertThrows(JsonNotExistsException.class, () -> {
            try (Stream<Product> productStream = jsonLoader.execute("invalid/path.json", Product.class)) {
                productStream.toList();
            }
        });
    }
}
