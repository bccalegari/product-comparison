package com.mercadolivre.productcomparison.service;

import com.mercadolivre.productcomparison.exception.ProductNotFoundException;
import com.mercadolivre.productcomparison.model.*;
import com.mercadolivre.productcomparison.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductService productService;

    @Test
    void shouldReturnProductsWhenRepositoryReturnsData() {
        when(productRepository.findAll(any(Pagination.class), any(Filter.class), any(Sort.class))).thenReturn(
                new Page<>(
                        List.of(
                                new Product(
                                        UUID.randomUUID().toString(), "Mock Product",
                                        "Mock URL", "Mock Description",
                                        99.99, 2.4, Map.of("color", "red", "size", "M")
                                ),
                                new Product(
                                        UUID.randomUUID().toString(), "Another Product",
                                        "Another URL", "Another Description",
                                        149.99, 4.5, Map.of("color", "blue", "size", "L")
                                )
                        ),
                        1,
                        2,
                        2,
                        2,
                        1
                )
        );

        var productsPage = productService.findAll(mock(Pagination.class), mock(Filter.class), mock(Sort.class));
        assertNotNull(productsPage);
        assertEquals(2, productsPage.elements().size());
        assertEquals(1, productsPage.page());
        assertEquals(2, productsPage.size());
        assertEquals(2, productsPage.totalFilteredItems());
        assertEquals(2, productsPage.totalItems());
        verify(productRepository).findAll(any(Pagination.class), any(Filter.class), any(Sort.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsNoData() {
        when(productRepository.findAll(any(Pagination.class), any(Filter.class), any(Sort.class))).thenReturn(
                new Page<>(
                        List.of(),
                        1,
                        10,
                        0,
                        0,
                        0
                )
        );
        var productsPage = productService.findAll(mock(Pagination.class), mock(Filter.class), mock(Sort.class));
        assertNotNull(productsPage);
        assertEquals(0, productsPage.elements().size());
        assertEquals(1, productsPage.page());
        assertEquals(10, productsPage.size());
        assertEquals(0, productsPage.totalFilteredItems());
        assertEquals(0, productsPage.totalItems());
        verify(productRepository).findAll(any(Pagination.class), any(Filter.class), any(Sort.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void shouldReturnProductWhenRepositoryFindsById() {
        var productId = UUID.randomUUID().toString();
        var stubProduct = new Product(
                productId, "Test Product",
                "Test URL", "Test Description",
                199.99, 3.8, Map.of("color", "green", "size", "S")
        );
        when(productRepository.findById(productId)).thenReturn(java.util.Optional.of(stubProduct));

        var product = productService.findById(productId);
        assertNotNull(product);
        assertEquals(stubProduct, product);
        verify(productRepository).findById(productId);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void shouldThrowProductNotFoundExceptionWhenRepositoryDoesNotFindById() {
        var productId = UUID.randomUUID().toString();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(productId));

        verify(productRepository).findById(productId);
        verifyNoMoreInteractions(productRepository);
    }
}
