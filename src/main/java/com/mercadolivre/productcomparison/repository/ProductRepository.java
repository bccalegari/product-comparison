package com.mercadolivre.productcomparison.repository;

import com.mercadolivre.productcomparison.model.Filter;
import com.mercadolivre.productcomparison.model.Pagination;
import com.mercadolivre.productcomparison.model.Sort;
import com.mercadolivre.productcomparison.model.Page;
import com.mercadolivre.productcomparison.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Page<Product> findAll(Pagination pagination, Filter filter, Sort sort);
    Long count();
    Optional<Product> findById(String id);
}
