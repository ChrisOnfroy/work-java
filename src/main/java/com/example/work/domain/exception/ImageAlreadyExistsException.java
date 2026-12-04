package com.example.work.domain.exception;

public class ImageAlreadyExistsException extends RuntimeException {

    public ImageAlreadyExistsException(Long productId) {
        super("El producto " + productId + " ya tiene imagen; use PUT para reemplazarla");
    }
}
