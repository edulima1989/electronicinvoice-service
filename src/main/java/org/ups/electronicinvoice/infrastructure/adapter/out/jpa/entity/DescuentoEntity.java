package org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import org.ups.electronicinvoice.domain.model.DescuentoTipo;

@Entity
@Table(name = "descuentos")
@Data
public class DescuentoEntity {

  @Id
  private Long id;

  @Enumerated(EnumType.STRING)
  private DescuentoTipo tipo;

  private BigDecimal valor;

  private LocalDate vigenciaDesde;

  private LocalDate vigenciaHasta;
}
