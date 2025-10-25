package com.mercadolivre.productcomparison.repository;

import com.mercadolivre.productcomparison.model.Filter;
import com.mercadolivre.productcomparison.model.Pagination;
import com.mercadolivre.productcomparison.model.Sort;
import com.mercadolivre.productcomparison.model.Page;
import com.mercadolivre.productcomparison.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Stream;

@Component
@Slf4j
@RequiredArgsConstructor
public class ProductJsonRepository implements ProductRepository {
    private final JsonLoader<Product> jsonLoader;
    private final ProductQueryProcessor productQueryProcessor;

    @Value("${products.json.path}") private String productsJsonPath;

    @Override
    public Page<Product> findAll(Pagination pagination, Filter filter, Sort sort) {
        try (Stream<Product> productStream = jsonLoader.execute(productsJsonPath, Product.class)) {
            var queryResult = productQueryProcessor.execute(productStream, filter, sort, pagination);
            return new Page<>(
                    queryResult.elements(),
                    pagination.page(),
                    pagination.size(),
                    queryResult.totalFilteredItems(),
                    count(),
                    (long) Math.ceil((double) queryResult.totalFilteredItems() / pagination.size())
            );
        }
    }

    @Override
    public Long count() {
        try (Stream<Product> productStream = jsonLoader.execute(productsJsonPath, Product.class)) {
            return productStream.count();
        }
    }

    @Override
    public Optional<Product> findById(String id) {
        try (Stream<Product> productStream = jsonLoader.execute(productsJsonPath, Product.class)) {
            return productStream
                    .filter(product -> product.id().equals(id))
                    .findFirst();
        }
    }
}