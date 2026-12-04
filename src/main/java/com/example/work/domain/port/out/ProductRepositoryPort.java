package com.example.work.domain.port.out;

import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;

import java.util.List;
import java.util.Optional;

/** Puerto de salida: persistencia de productos. */
public interface ProductRepositoryPort {

    /** Inserta o actualiza (según tenga id) y devuelve el producto con sus fechas asignadas. */
    Product save(Product product);

    Optional<Product> findById(Long id);

    /** Si {@code status} es null devuelve todos los productos. */
    List<Product> findAll(ProductStatus status);

    void deleteById(Long id);
}
