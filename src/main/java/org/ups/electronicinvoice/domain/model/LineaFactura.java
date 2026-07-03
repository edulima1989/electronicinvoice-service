package org.ups.electronicinvoice.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.ups.electronicinvoice.domain.exception.FacturaInvalidaException;

public class LineaFactura {

  private final Long productoId;
  private final String descripcionProducto;
  private final Integer cantidad;
  private final BigDecimal precioUnitario;
  private final BigDecimal descuentoAplicado;
  private final BigDecimal subtotal;

  public LineaFactura(Long productoId, String descripcionProducto, Integer cantidad,
      BigDecimal precioUnitario, BigDecimal descuentoAplicado, BigDecimal subtotal) {
    this.productoId = productoId;
    this.descripcionProducto = descripcionProducto;
    this.cantidad = cantidad;
    this.precioUnitario = precioUnitario;
    this.descuentoAplicado = descuentoAplicado;
    this.subtotal = subtotal;
  }

  public Long getProductoId() {
    return productoId;
  }

  public String getDescripcionProducto() {
    return descripcionProducto;
  }

  public Integer getCantidad() {
    return cantidad;
  }

  public BigDecimal getPrecioUnitario() {
    return precioUnitario;
  }

  public BigDecimal getDescuentoAplicado() {
    return descuentoAplicado;
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public static LineaFactura crearDesde(Producto producto, Integer cantidad) {
    if (cantidad == null || cantidad < 1) {
      throw new FacturaInvalidaException("La cantidad debe ser mayor o igual a 1");
    }

    BigDecimal precioUnitario = producto.getPrecioUnitario();
    Descuento descuento = producto.getDescuentoActivo();
    BigDecimal descuentoAplicado = (descuento != null && descuento.estaActivo())
        ? descuento.calcularDescuentoAplicado(precioUnitario)
        : BigDecimal.ZERO;

    if (descuentoAplicado.compareTo(precioUnitario) > 0) {
      throw new FacturaInvalidaException("El descuento no puede exceder el precio unitario");
    }

    BigDecimal subtotal = precioUnitario.subtract(descuentoAplicado)
        .multiply(BigDecimal.valueOf(cantidad))
        .setScale(2, RoundingMode.HALF_UP);

    return new LineaFactura(producto.getId(), producto.getNombre(), cantidad,
        precioUnitario, descuentoAplicado.setScale(2, RoundingMode.HALF_UP), subtotal);
  }
}
