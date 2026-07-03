package org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Data;

@Entity
@Table(name = "productos")
@Data
public class ProductoEntity {

  @Id
  private Long id;

  private String nombre;

  private BigDecimal precioUnitario;

  @OneToOne(fetch = FetchType.EAGER, optional = true)
  @JoinColumn(name = "descuento_id")
  private DescuentoEntity descuento;
}
