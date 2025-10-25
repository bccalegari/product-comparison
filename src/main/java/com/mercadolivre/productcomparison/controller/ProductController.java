package com.mercadolivre.productcomparison.controller;

import com.mercadolivre.productcomparison.model.*;
import com.mercadolivre.productcomparison.service.ProductService;
import io.micrometer.tracing.Tracer;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/products")
@Slf4j
@RequiredArgsConstructor
public class ProductController {
    private final Tracer tracer;
    private final ProductService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAll(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be at least 1") Long page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 20, message = "Size must be at most 20") Long size,

            @RequestParam(required = false)
            @Size(min = 2, max = 200, message = "Product name must be between 2 and 200 characters")
            String productName,
            @RequestParam(required = false, name = "min_price") @Min(value = 0, message = "Min price must be at least 0")
            Double minPrice,
            @RequestParam(required = false, name = "max_price")
            @Min(value = 0, message = "Max price must be at least 0")
            Double maxPrice,
            @RequestParam(required = false, name = "min_rating")
            @Min(value = 0, message = "Min rating must be at least 0")
            Double minRating,

            @RequestParam(required = false) @Parameter(description = "Example: key1:value1,key2:value2")
            String specifications,

            @RequestParam(defaultValue = "name", name = "sort_by") String sortBy,
            @RequestParam(defaultValue = "ASC") SortOrder order
    ) {
        var pagination = new Pagination(page, size);
        var filter = new Filter(
                productName, minPrice, maxPrice,
                minRating, Filter.parseSpecifications(specifications)
        );
        var sort = new Sort(sortBy, order);
        log.info("GET /products called, pagination: {}, filter: {}, sort: {}", pagination, filter, sort);
        var response = ApiResponse.success(service.findAll(pagination, filter, sort));
        log.info("GET /products called successfully, response: {}", response);
        return ResponseEntity.ok()
                .header("X-Request-ID", Objects.requireNonNull(tracer.currentSpan()).context().traceId())
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getById(@PathVariable String id) {
        log.info("GET /products/id called, id: {}", id);
        var product = service.findById(id);
        var response = ApiResponse.success(product);
        log.info("GET /products/id called successfully, id: {}, response: {}", id, response);
        return ResponseEntity.ok()
                .header("X-Request-ID", Objects.requireNonNull(tracer.currentSpan()).context().traceId())
                .body(response);
    }
}
