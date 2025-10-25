package com.mercadolivre.productcomparison.model;

import java.util.List;

public record ProductQueryResult(List<Product> elements, long totalFilteredItems) {}
