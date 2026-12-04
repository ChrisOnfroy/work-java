package com.example.work.domain.exception;

public class ProductImageNotFoundException extends RuntimeException {

    public ProductImageNotFoundException(Long productId) {
        super("El producto " + productId + " no tiene imagen asociada");
    }
}
