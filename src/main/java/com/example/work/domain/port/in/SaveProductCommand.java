package com.example.work.domain.port.in;

import com.example.work.domain.model.ProductStatus;

import java.math.BigDecimal;

/** Datos para crear o actualizar un producto. */
public record SaveProductCommand(
        String name,
        String description,
        BigDecimal price,
        int stock,
        ProductStatus status) {
}
