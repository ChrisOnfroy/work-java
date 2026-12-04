package com.example.work.infrastructure.adapter.in.web.dto;

import com.example.work.domain.model.ProductStatus;
import com.example.work.domain.port.in.SaveProductCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para crear o actualizar un producto")
public record ProductRequest(

        @Schema(example = "Teclado mecánico")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @Schema(example = "Teclado con switches rojos y layout en español")
        @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
        String description,

        @Schema(example = "199900.00")
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", inclusive = false, message = "El precio debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal price,

        @Schema(example = "25")
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Schema(description = "Si se omite al crear, el producto queda ACTIVE", example = "ACTIVE")
        ProductStatus status) {

    public SaveProductCommand toCommand() {
        return new SaveProductCommand(name, description, price, stock, status);
    }
}
