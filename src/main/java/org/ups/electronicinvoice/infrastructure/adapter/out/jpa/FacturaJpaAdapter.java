package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;
import org.ups.electronicinvoice.application.port.out.GuardarFacturaPort;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.LineaFactura;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.FacturaEntity;
import org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity.LineaFacturaEntity;

@Component
public class FacturaJpaAdapter implements GuardarFacturaPort {

  private final FacturaJpaRepository repository;
  private final EntityManager entityManager;

  public FacturaJpaAdapter(FacturaJpaRepository repository, EntityManager entityManager) {
    this.repository = repository;
    this.entityManager = entityManager;
  }

  @Override
  public String generarNumeroFactura() {
    Number secuencia = (Number) entityManager
        .createNativeQuery("VALUES NEXT VALUE FOR seq_numero_factura")
        .getSingleResult();
    return String.format("F-%d-%06d", LocalDate.now().getYear(), secuencia.longValue());
  }

  @Override
  public Factura guardar(Factura factura) {
    FacturaEntity entity = toEntity(factura);
    FacturaEntity guardada = repository.save(entity);
    return toDomain(guardada);
  }

  private FacturaEntity toEntity(Factura factura) {
    FacturaEntity entity = new FacturaEntity();
    entity.setNumero(factura.getNumero());
    entity.setFechaEmision(factura.getFechaEmision());
    Cliente cliente = factura.getCliente();
    entity.setClienteId(cliente.getId());
    entity.setClienteNombre(cliente.getNombre());
    entity.setClienteIdentificacionFiscal(cliente.getIdentificacionFiscal());
    entity.setClienteDireccion(cliente.getDireccion());
    entity.setBaseImponible(factura.getBaseImponible());
    entity.setTasaIva(factura.getTasaIva());
    entity.setIva(factura.getIva());
    entity.setTotal(factura.getTotal());

    List<LineaFacturaEntity> lineas = factura.getLineas().stream()
        .map(linea -> toEntity(linea, entity))
        .toList();
    entity.setLineas(lineas);

    return entity;
  }

  private LineaFacturaEntity toEntity(LineaFactura linea, FacturaEntity factura) {
    LineaFacturaEntity entity = new LineaFacturaEntity();
    entity.setFactura(factura);
    entity.setProductoId(linea.getProductoId());
    entity.setDescripcionProducto(linea.getDescripcionProducto());
    entity.setCantidad(linea.getCantidad());
    entity.setPrecioUnitario(linea.getPrecioUnitario());
    entity.setDescuentoAplicado(linea.getDescuentoAplicado());
    entity.setSubtotal(linea.getSubtotal());
    return entity;
  }

  private Factura toDomain(FacturaEntity entity) {
    Cliente cliente = new Cliente(entity.getClienteId(), entity.getClienteNombre(),
        entity.getClienteIdentificacionFiscal(), entity.getClienteDireccion());

    List<LineaFactura> lineas = entity.getLineas().stream()
        .map(this::toDomain)
        .toList();

    return new Factura(entity.getId(), entity.getNumero(), entity.getFechaEmision(), cliente, lineas,
        entity.getBaseImponible(), entity.getTasaIva(), entity.getIva(), entity.getTotal());
  }

  private LineaFactura toDomain(LineaFacturaEntity entity) {
    return new LineaFactura(entity.getProductoId(), entity.getDescripcionProducto(), entity.getCantidad(),
        entity.getPrecioUnitario(), entity.getDescuentoAplicado(), entity.getSubtotal());
  }
}
