package com.mercadolivre.productcomparison.model;

import java.util.List;

public record Page<T>(
        List<T> elements, long page, long size, long totalFilteredItems, long totalItems, long totalPages
) {}
