package com.mercadolivre.productcomparison.repository;

import com.mercadolivre.productcomparison.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductJsonRepositoryTest {
    @Mock private JsonLoader<Product> jsonLoader;
    @Mock private ProductQueryProcessor productQueryProcessor;
    @InjectMocks private ProductJsonRepository productJsonRepository;

    private final String productsJsonPath = "mockProducts.json";

    private List<Product> products;
    private Stream<Product> productStream;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(productJsonRepository, "productsJsonPath", productsJsonPath);

        products = List.of(
                new Product(
                        "1", "Product 1", "mockUrl1", "Description 1",
                        10.0, 4.5, Map.of("color", "red")),
                new Product(
                        "2", "Product 2", "mockUrl2", "Description 2",
                        20.0, 4.0, Map.of("color", "blue"))
        );
        productStream = products.stream();
    }

    @Test
    void shouldReturnAnPageOfProductsWhenFindAllIsCalled() {
        var mockQueryResult = new ProductQueryResult(products, 2L);
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("name", SortOrder.ASC);


        when(jsonLoader.execute(productsJsonPath, Product.class)).thenReturn(productStream);
        when(productQueryProcessor.execute(productStream, filter, sort, pagination)).thenReturn(mockQueryResult);

        var page = productJsonRepository.findAll(pagination, filter, sort);

        assertNotNull(page);
        assertEquals(2, page.elements().size());
        assertEquals(1L, page.page());
        assertEquals(10L, page.size());
        assertEquals(2L, page.totalFilteredItems());
        assertEquals(2L, page.totalItems());
        assertEquals(1L, page.totalPages());

        verify(jsonLoader, times(2)).execute(productsJsonPath, Product.class);
        verify(productQueryProcessor).execute(productStream, filter, sort, pagination);
        verifyNoMoreInteractions(jsonLoader, productQueryProcessor);
    }

    @Test
    void shouldReturnCountOfProductsWhenCountIsCalled() {
        when(jsonLoader.execute(productsJsonPath, Product.class)).thenReturn(productStream);

        var count = productJsonRepository.count();

        assertEquals(2L, count);

        verify(jsonLoader).execute(productsJsonPath, Product.class);
        verifyNoMoreInteractions(jsonLoader, productQueryProcessor);
    }

    @Test
    void shouldReturnOptionalProductWhenFindByIdIsCalled() {
        when(jsonLoader.execute(productsJsonPath, Product.class)).thenReturn(productStream);

        var productOpt = productJsonRepository.findById("1");

        assertNotNull(productOpt);
        assertTrue(productOpt.isPresent());
        assertEquals("1", productOpt.get().id());

        verify(jsonLoader).execute(productsJsonPath, Product.class);
        verifyNoMoreInteractions(jsonLoader, productQueryProcessor);
    }

    @Test
    void shouldReturnEmptyOptionalWhenFindByIdIsCalledWithNonExistingId() {
        when(jsonLoader.execute(productsJsonPath, Product.class)).thenReturn(productStream);

        var productOpt = productJsonRepository.findById("non-existing-id");

        assertNotNull(productOpt);
        assertFalse(productOpt.isPresent());

        verify(jsonLoader).execute(productsJsonPath, Product.class);
        verifyNoMoreInteractions(jsonLoader, productQueryProcessor);
    }
}
