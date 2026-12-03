package com.mrtlptkn.demoapp01.step03;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

// Northwind OData JSON alanları ile birebir eşleşir (ProductID, ProductName, UnitPrice, UnitsInStock).
public record ProductDto(
        Integer ProductID,
        String ProductName,
        BigDecimal UnitPrice,
        Integer UnitsInStock
) {
}
