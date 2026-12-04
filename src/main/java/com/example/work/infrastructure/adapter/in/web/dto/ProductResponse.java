package com.example.work.infrastructure.adapter.in.web.dto;

import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;
import com.example.work.infrastructure.adapter.in.web.ApiRoutes;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        ProductStatus status,
        @Schema(description = "Ruta para consultar la imagen; null si el producto no tiene imagen",
                example = "/api/v1/products/1/image")
        String imageUrl,
        Instant createdAt,
        Instant updatedAt) {

    public static ProductResponse from(Product product) {
        String imageUrl = product.hasImage()
                ? ApiRoutes.PRODUCTS_V1 + "/" + product.id() + "/image" : null;
        return new ProductResponse(product.id(), product.name(), product.description(),
                product.price(), product.stock(), product.status(), imageUrl,
                product.createdAt(), product.updatedAt());
    }
}
