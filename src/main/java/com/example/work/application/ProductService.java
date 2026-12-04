package com.example.work.application;

import com.example.work.domain.exception.ImageAlreadyExistsException;
import com.example.work.domain.exception.ProductImageNotFoundException;
import com.example.work.domain.exception.ProductNotFoundException;
import com.example.work.domain.model.ImageType;
import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;
import com.example.work.domain.port.in.ProductImageUseCase;
import com.example.work.domain.port.in.ProductUseCase;
import com.example.work.domain.port.in.SaveProductCommand;
import com.example.work.domain.port.out.ImageStoragePort;
import com.example.work.domain.port.out.ProductRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de productos e imágenes. Solo conoce los puertos (interfaces) del dominio, nunca
 * JPA, el sistema de archivos ni HTTP.
 */
@Service
@Transactional
public class ProductService implements ProductUseCase, ProductImageUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepositoryPort products;
    private final ImageStoragePort images;

    public ProductService(ProductRepositoryPort products, ImageStoragePort images) {
        this.products = products;
        this.images = images;
    }

    @Override
    public Product create(SaveProductCommand command) {
        return products.save(Product.create(command.name(), command.description(), command.price(),
                command.stock(), command.status()));
    }

    @Override
    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> list(ProductStatus status) {
        return products.findAll(status);
    }

    @Override
    public Product update(Long id, SaveProductCommand command) {
        Product current = getById(id);
        return products.save(current.withDetails(command.name(), command.description(),
                command.price(), command.stock(), command.status()));
    }

    @Override
    public void delete(Long id) {
        Product product = getById(id);
        products.deleteById(id);
        if (product.hasImage()) {
            deleteImageQuietly(product.imageKey());
        }
    }

    @Override
    public Product uploadImage(Long productId, byte[] content) {
        Product product = getById(productId);
        if (product.hasImage()) {
            throw new ImageAlreadyExistsException(productId);
        }
        return attachImage(product, content);
    }

    @Override
    public Product replaceImage(Long productId, byte[] content) {
        Product product = getById(productId);
        String previousKey = product.imageKey();
        Product updated = attachImage(product, content);
        if (previousKey != null) {
            deleteImageQuietly(previousKey);
        }
        return updated;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductImage getImage(Long productId) {
        Product product = getById(productId);
        if (!product.hasImage()) {
            throw new ProductImageNotFoundException(productId);
        }
        byte[] content = images.load(product.imageKey())
                .orElseThrow(() -> new ProductImageNotFoundException(productId));
        return new ProductImage(content, product.imageContentType());
    }

    /** Valida y guarda el archivo; si falla el guardado en BD, borra el archivo recién creado. */
    private Product attachImage(Product product, byte[] content) {
        ImageType type = ImageType.detect(content);
        String key = images.store(content, type.extension());
        try {
            return products.save(product.withImage(key, type));
        } catch (RuntimeException e) {
            deleteImageQuietly(key);
            throw e;
        }
    }

    /** Un archivo huérfano no debe impedir que la operación principal termine. */
    private void deleteImageQuietly(String key) {
        try {
            images.delete(key);
        } catch (RuntimeException e) {
            log.warn("No se pudo borrar la imagen {}", key, e);
        }
    }
}
