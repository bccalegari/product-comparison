package com.mercadolivre.productcomparison.repository;

import com.mercadolivre.productcomparison.exception.InvalidSortByFieldException;
import com.mercadolivre.productcomparison.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProductQueryProcessorTest {
    private final ProductQueryProcessor productQueryProcessor = new ProductQueryProcessor();
    private Stream<Product> products;

    @BeforeEach
    void setup() {
        products = Stream.of(
                new Product(
                        "1", "Product 1", "mockUrl1", "Description 1",
                        10.0, 4.5, Map.of("color", "red")),
                new Product(
                        "2", "Product 2", "mockUrl2", "Description 2",
                        20.0, 4.0, Map.of("color", "blue")),
                new Product(
                        "3", "Another Product", "mockUrl3", "Description 3",
                        15.0, 3.5, Map.of("color", "green"))
        );
    }

    @Test
    void shouldPaginateProductsWhenPaginationIsValid() {
        var pagination = new Pagination(1L, 2L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("name", SortOrder.ASC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(2, productQueryResult.elements().size());
        assertEquals(2, productQueryResult.totalFilteredItems());
    }

    @Test
    void shouldFilterProductsByNameWhenNameIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter("Another", null, null, null, null);
        var sort = new Sort("name", SortOrder.ASC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(1, productQueryResult.elements().size());
        assertEquals(1, productQueryResult.totalFilteredItems());
    }

    @Test
    void shouldFilterProductsByPriceRangeWhenMinAndMaxPriceAreProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, 12.0, 18.0, null, null);
        var sort = new Sort("price", SortOrder.ASC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(1, productQueryResult.elements().size());
        assertEquals(1, productQueryResult.totalFilteredItems());
    }

    @Test
    void shouldFilterProductsByRatingWhenMinRatingIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, 4.0, null);
        var sort = new Sort("rating", SortOrder.DESC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(2, productQueryResult.elements().size());
        assertEquals(2, productQueryResult.totalFilteredItems());
    }

    @Test
    void shouldFilterProductsBySpecificationsWhenSpecificationsAreProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, Map.of("color", "red"));
        var sort = new Sort("name", SortOrder.ASC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(1, productQueryResult.elements().size());
        assertEquals(1, productQueryResult.totalFilteredItems());
    }

    @Test
    void shouldSortProductsByNameInAscendingOrderWhenSortByNameAscIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("name", SortOrder.ASC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals("Another Product", productQueryResult.elements().get(0).name());
        assertEquals("Product 1", productQueryResult.elements().get(1).name());
        assertEquals("Product 2", productQueryResult.elements().get(2).name());
    }

    @Test
    void shouldSortProductsByPriceInDescendingOrderWhenSortByPriceDescIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("price", SortOrder.DESC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(20.0, productQueryResult.elements().get(0).price());
        assertEquals(15.0, productQueryResult.elements().get(1).price());
        assertEquals(10.0, productQueryResult.elements().get(2).price());
    }

    @Test
    void shouldSortProductsByRatingInDescendingOrderWhenSortByRatingDescIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("rating", SortOrder.DESC);

        var productQueryResult = productQueryProcessor.execute(products, filter, sort, pagination);

        assertEquals(4.5, productQueryResult.elements().get(0).rating());
        assertEquals(4.0, productQueryResult.elements().get(1).rating());
        assertEquals(3.5, productQueryResult.elements().get(2).rating());
    }

    @Test
    void shouldThrowInvalidSortByFieldExceptionWhenInvalidSortByFieldIsProvided() {
        var pagination = new Pagination(1L, 10L);
        var filter = new Filter(null, null, null, null, null);
        var sort = new Sort("invalidField", SortOrder.ASC);

        assertThrows(InvalidSortByFieldException.class, () -> {
            productQueryProcessor.execute(products, filter, sort, pagination);
        });
    }
}
