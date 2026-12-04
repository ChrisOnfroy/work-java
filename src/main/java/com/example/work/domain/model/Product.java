package com.example.work.domain.model;

import com.example.work.domain.exception.InvalidProductException;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Producto del catálogo. Es Java puro (sin JPA ni Spring) y garantiza sus propias reglas de negocio:
 * nombre obligatorio, precio mayor que cero y stock no negativo.
 *
 * <p>Es inmutable: las operaciones de cambio devuelven una copia. Las fechas de creación y
 * actualización las asigna la persistencia de forma automática.
 *
 * @param imageKey         identificador de la imagen en el almacenamiento (nunca la imagen en sí)
 * @param imageContentType tipo MIME de la imagen almacenada
 */
public record Product(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        ProductStatus status,
        String imageKey,
        String imageContentType,
        Instant createdAt,
        Instant updatedAt) {

    public static final int NAME_MAX_LENGTH = 150;
    public static final int DESCRIPTION_MAX_LENGTH = 1000;

    public Product {
        if (name == null || name.isBlank()) {
            throw new InvalidProductException("El nombre del producto es obligatorio");
        }
        name = name.trim();
        if (name.length() > NAME_MAX_LENGTH) {
            throw new InvalidProductException(
                    "El nombre no puede superar los " + NAME_MAX_LENGTH + " caracteres");
        }
        if (description != null && description.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidProductException(
                    "La descripción no puede superar los " + DESCRIPTION_MAX_LENGTH + " caracteres");
        }
        if (price == null || price.signum() <= 0) {
            throw new InvalidProductException("El precio debe ser mayor que cero");
        }
        if (stock < 0) {
            throw new InvalidProductException("El stock no puede ser negativo");
        }
        if (status == null) {
            throw new InvalidProductException("El estado del producto es obligatorio");
        }
    }

    /** Crea un producto nuevo; si no se indica estado queda activo. */
    public static Product create(String name, String description, BigDecimal price, int stock,
                                 ProductStatus status) {
        return new Product(null, name, description, price, stock,
                status == null ? ProductStatus.ACTIVE : status, null, null, null, null);
    }

    public Product withDetails(String name, String description, BigDecimal price, int stock,
                               ProductStatus status) {
        return new Product(id, name, description, price, stock,
                status == null ? this.status : status, imageKey, imageContentType, createdAt, updatedAt);
    }

    public Product withImage(String imageKey, ImageType type) {
        return new Product(id, name, description, price, stock, status,
                imageKey, type.contentType(), createdAt, updatedAt);
    }

    public boolean hasImage() {
        return imageKey != null;
    }
}
