package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.FacturaEntity;

public interface FacturaJpaRepository extends JpaRepository<FacturaEntity, Long> {
}
