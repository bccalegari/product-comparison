package com.mercadolivre.productcomparison.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.Map;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Product(
        String id, String name, String imageUrl, String description,
        Double price, Double rating, Map<String, String> specifications
) {}
