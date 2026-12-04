package com.example.work.domain.port.in;

import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;

import java.util.List;

/** Puerto de entrada: casos de uso del CRUD de productos. */
public interface ProductUseCase {

    Product create(SaveProductCommand command);

    Product getById(Long id);

    /** Lista los productos; si {@code status} es null devuelve todos. */
    List<Product> list(ProductStatus status);

    Product update(Long id, SaveProductCommand command);

    /** Elimina el producto y su imagen asociada. */
    void delete(Long id);
}
