package org.ups.electronicinvoice.domain.model;

import java.math.BigDecimal;

public class Producto {

  private final Long id;
  private final String nombre;
  private final BigDecimal precioUnitario;
  private final Descuento descuentoActivo;

  public Producto(Long id, String nombre, BigDecimal precioUnitario, Descuento descuentoActivo) {
    this.id = id;
    this.nombre = nombre;
    this.precioUnitario = precioUnitario;
    this.descuentoActivo = descuentoActivo;
  }

  public Long getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public BigDecimal getPrecioUnitario() {
    return precioUnitario;
  }

  public Descuento getDescuentoActivo() {
    return descuentoActivo;
  }
}
