package com.mrtlptkn.demoapp01.step03;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ProductDto(
        @JsonProperty("product_id")
        Integer ProductID,
        @JsonProperty("name")
        String ProductName,
        @JsonProperty("price")
        BigDecimal UnitPrice,
        @JsonProperty("stock")
        Integer UnitsInStock
) {
}
