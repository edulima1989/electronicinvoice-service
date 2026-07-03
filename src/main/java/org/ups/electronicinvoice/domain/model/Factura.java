package org.ups.electronicinvoice.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.ups.electronicinvoice.domain.exception.FacturaInvalidaException;

public class Factura {

  private final Long id;
  private final String numero;
  private final LocalDateTime fechaEmision;
  private final Cliente cliente;
  private final List<LineaFactura> lineas;
  private final BigDecimal baseImponible;
  private final BigDecimal tasaIva;
  private final BigDecimal iva;
  private final BigDecimal total;

  public Factura(Long id, String numero, LocalDateTime fechaEmision, Cliente cliente,
      List<LineaFactura> lineas, BigDecimal baseImponible, BigDecimal tasaIva,
      BigDecimal iva, BigDecimal total) {
    this.id = id;
    this.numero = numero;
    this.fechaEmision = fechaEmision;
    this.cliente = cliente;
    this.lineas = lineas;
    this.baseImponible = baseImponible;
    this.tasaIva = tasaIva;
    this.iva = iva;
    this.total = total;
  }

  public Long getId() {
    return id;
  }

  public String getNumero() {
    return numero;
  }

  public LocalDateTime getFechaEmision() {
    return fechaEmision;
  }

  public Cliente getCliente() {
    return cliente;
  }

  public List<LineaFactura> getLineas() {
    return lineas;
  }

  public BigDecimal getBaseImponible() {
    return baseImponible;
  }

  public BigDecimal getTasaIva() {
    return tasaIva;
  }

  public BigDecimal getIva() {
    return iva;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public static Factura emitir(String numero, Cliente cliente, List<LineaFactura> lineas, BigDecimal tasaIva) {
    if (lineas == null || lineas.isEmpty()) {
      throw new FacturaInvalidaException("La factura debe tener al menos un producto");
    }

    BigDecimal baseImponible = lineas.stream()
        .map(LineaFactura::getSubtotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
    BigDecimal iva = baseImponible.multiply(tasaIva).setScale(2, RoundingMode.HALF_UP);
    BigDecimal total = baseImponible.add(iva);

    return new Factura(null, numero, LocalDateTime.now(), cliente, lineas, baseImponible, tasaIva, iva, total);
  }
}
