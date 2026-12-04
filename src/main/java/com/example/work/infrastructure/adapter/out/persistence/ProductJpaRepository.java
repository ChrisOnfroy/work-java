package com.example.work.infrastructure.adapter.out.persistence;

import com.example.work.domain.model.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findByStatusOrderByIdAsc(ProductStatus status);
}
