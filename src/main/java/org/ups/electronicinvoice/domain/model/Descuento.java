package org.ups.electronicinvoice.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Descuento {

  private final Long id;
  private final DescuentoTipo tipo;
  private final BigDecimal valor;
  private final LocalDate vigenciaDesde;
  private final LocalDate vigenciaHasta;

  public Descuento(Long id, DescuentoTipo tipo, BigDecimal valor, LocalDate vigenciaDesde, LocalDate vigenciaHasta) {
    this.id = id;
    this.tipo = tipo;
    this.valor = valor;
    this.vigenciaDesde = vigenciaDesde;
    this.vigenciaHasta = vigenciaHasta;
  }

  public Long getId() {
    return id;
  }

  public DescuentoTipo getTipo() {
    return tipo;
  }

  public BigDecimal getValor() {
    return valor;
  }

  public LocalDate getVigenciaDesde() {
    return vigenciaDesde;
  }

  public LocalDate getVigenciaHasta() {
    return vigenciaHasta;
  }

  public BigDecimal calcularDescuentoAplicado(BigDecimal precioUnitario) {
    if (tipo == DescuentoTipo.PORCENTAJE) {
      return precioUnitario.multiply(valor).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
    return valor.min(precioUnitario);
  }

  public boolean estaActivo() {
    LocalDate hoy = LocalDate.now();
    return !hoy.isBefore(vigenciaDesde) && !hoy.isAfter(vigenciaHasta);
  }
}
