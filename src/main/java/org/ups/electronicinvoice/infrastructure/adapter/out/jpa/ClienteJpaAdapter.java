package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import java.util.Optional;
import org.springframework.stereotype.Component;
import org.ups.electronicinvoice.application.port.out.BuscarClientePort;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.ClienteEntity;

@Component
public class ClienteJpaAdapter implements BuscarClientePort {

  private final ClienteJpaRepository repository;

  public ClienteJpaAdapter(ClienteJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Cliente> buscarPorId(Long clienteId) {
    return repository.findById(clienteId).map(this::toDomain);
  }

  private Cliente toDomain(ClienteEntity entity) {
    return new Cliente(entity.getId(), entity.getNombre(), entity.getIdentificacionFiscal(), entity.getDireccion());
  }
}
