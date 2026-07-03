package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.ProductoEntity;

public interface ProductoJpaRepository extends JpaRepository<ProductoEntity, Long> {
}
