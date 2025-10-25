package com.mercadolivre.productcomparison.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Filter(
        String name, Double minPrice, Double maxPrice,
        Double minRating, Map<String,String> specifications
) {
    public static Map<String, String> parseSpecifications(String specifications) {
        if (specifications == null || specifications.isEmpty()) {
            return Map.of();
        }
        return Arrays.stream(specifications.split(","))
                .map(spec -> spec.split(":"))
                .filter(parts -> parts.length == 2)
                .collect(Collectors.toMap(parts -> parts[0], parts -> parts[1]));
    }
}
