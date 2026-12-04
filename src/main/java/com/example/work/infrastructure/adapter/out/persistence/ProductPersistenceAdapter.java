package com.example.work.infrastructure.adapter.out.persistence;

import com.example.work.domain.model.Product;
import com.example.work.domain.model.ProductStatus;
import com.example.work.domain.port.out.ProductRepositoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Adaptador de salida: implementa el puerto de persistencia usando Spring Data JPA. */
@Component
class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final ProductJpaRepository jpaRepository;

    ProductPersistenceAdapter(ProductJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = product.id() == null
                ? new ProductEntity()
                : jpaRepository.findById(product.id()).orElseGet(ProductEntity::new);
        copyToEntity(product, entity);
        return toDomain(jpaRepository.saveAndFlush(entity));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id).map(ProductPersistenceAdapter::toDomain);
    }

    @Override
    public List<Product> findAll(ProductStatus status) {
        List<ProductEntity> entities = status == null
                ? jpaRepository.findAll(Sort.by("id"))
                : jpaRepository.findByStatusOrderByIdAsc(status);
        return entities.stream().map(ProductPersistenceAdapter::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    // Las fechas (createdAt/updatedAt) no se copian: las gestiona Hibernate automáticamente.
    private static void copyToEntity(Product product, ProductEntity entity) {
        entity.setName(product.name());
        entity.setDescription(product.description());
        entity.setPrice(product.price());
        entity.setStock(product.stock());
        entity.setStatus(product.status());
        entity.setImageKey(product.imageKey());
        entity.setImageContentType(product.imageContentType());
    }

    private static Product toDomain(ProductEntity entity) {
        return new Product(entity.getId(), entity.getName(), entity.getDescription(),
                entity.getPrice(), entity.getStock(), entity.getStatus(), entity.getImageKey(),
                entity.getImageContentType(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
