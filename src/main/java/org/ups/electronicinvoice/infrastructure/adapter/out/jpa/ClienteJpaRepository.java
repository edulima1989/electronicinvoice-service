package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.ClienteEntity;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {
}
