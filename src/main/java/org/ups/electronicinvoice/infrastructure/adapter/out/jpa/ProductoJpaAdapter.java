package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import java.util.Optional;
import org.springframework.stereotype.Component;
import org.ups.electronicinvoice.application.port.out.BuscarProductoPort;
import org.ups.electronicinvoice.domain.model.Descuento;
import org.ups.electronicinvoice.domain.model.Producto;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.DescuentoEntity;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.ProductoEntity;

@Component
public class ProductoJpaAdapter implements BuscarProductoPort {

  private final ProductoJpaRepository repository;

  public ProductoJpaAdapter(ProductoJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Producto> buscarPorId(Long productoId) {
    return repository.findById(productoId).map(this::toDomain);
  }

  private Producto toDomain(ProductoEntity entity) {
    Descuento descuento = entity.getDescuento() != null ? toDomain(entity.getDescuento()) : null;
    return new Producto(entity.getId(), entity.getNombre(), entity.getPrecioUnitario(), descuento);
  }

  private Descuento toDomain(DescuentoEntity entity) {
    return new Descuento(entity.getId(), entity.getTipo(), entity.getValor(),
        entity.getVigenciaDesde(), entity.getVigenciaHasta());
  }
}
