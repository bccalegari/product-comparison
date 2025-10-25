package com.mercadolivre.productcomparison.repository;

import com.mercadolivre.productcomparison.model.*;
import com.mercadolivre.productcomparison.exception.InvalidSortByFieldException;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ProductQueryProcessor {
    public ProductQueryResult execute(Stream<Product> products, Filter filter, Sort sort, Pagination pagination) {
        return products
                .filter(p -> filterByField(p, filter))
                .sorted((p1,p2) -> sortByField(p1,p2, sort))
                .skip((pagination.page() - 1) * pagination.size())
                .limit(pagination.size())
                .collect(Collectors.teeing(
                        Collectors.toList(),
                        Collectors.counting(),
                        ProductQueryResult::new
                ));
    }

    private boolean filterByField(Product product, Filter filter) {
        if (filter.name() != null && !product.name().toLowerCase()
                .contains(filter.name().toLowerCase())) {
            return false;
        }
        if (filter.minPrice() != null && product.price() < filter.minPrice()) {
            return false;
        }
        if (filter.maxPrice() != null && product.price() > filter.maxPrice()) {
            return false;
        }
        if (filter.minRating() != null && product.rating() < filter.minRating()) {
            return false;
        }
        if (filter.specifications() != null) {
            for (var entry : filter.specifications().entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (!product.specifications().containsKey(key) ||
                        !product.specifications().get(key).toLowerCase().contains(value.toLowerCase())) {
                    return false;
                }
            }
        }
        return true;
    }

    public int sortByField(Product p1, Product p2, Sort sort) {
        int comparison;
        switch (sort.by()) {
            case "name" -> comparison = p1.name().compareToIgnoreCase(p2.name());
            case "price" -> comparison = Double.compare(p1.price(), p2.price());
            case "rating" -> comparison = Double.compare(p1.rating(), p2.rating());
            default -> throw new InvalidSortByFieldException("Invalid sort by field: " + sort.by());
        }
        return sort.order() == SortOrder.ASC ? comparison : -comparison;
    }
}



