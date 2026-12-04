package com.example.work.domain.port.in;

import com.example.work.domain.model.Product;

/** Puerto de entrada: casos de uso de la imagen de un producto. */
public interface ProductImageUseCase {

    /** Asocia una imagen por primera vez; falla si el producto ya tiene una. */
    Product uploadImage(Long productId, byte[] content);

    /** Reemplaza la imagen actual (o la crea si el producto aún no tiene). */
    Product replaceImage(Long productId, byte[] content);

    ProductImage getImage(Long productId);

    record ProductImage(byte[] content, String contentType) {
    }
}
