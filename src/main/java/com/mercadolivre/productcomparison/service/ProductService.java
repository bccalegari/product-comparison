package com.mercadolivre.productcomparison.service;

import com.mercadolivre.productcomparison.model.Filter;
import com.mercadolivre.productcomparison.model.Pagination;
import com.mercadolivre.productcomparison.model.Sort;
import com.mercadolivre.productcomparison.exception.ProductNotFoundException;
import com.mercadolivre.productcomparison.model.Page;
import com.mercadolivre.productcomparison.model.Product;
import com.mercadolivre.productcomparison.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;

    public Page<Product> findAll(Pagination pagination, Filter filter, Sort sort) {
        return repository.findAll(pagination, filter, sort);
    }

    public Product findById(String id) {
        return repository.findById(id).orElseThrow(() -> {
            log.error("Product with id {} not found", id);
            return new ProductNotFoundException();
        });
    }
}
