package org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Data;

@Entity
@Table(name = "lineas_factura")
@Data
public class LineaFacturaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "factura_id")
  private FacturaEntity factura;

  private Long productoId;

  private String descripcionProducto;

  private Integer cantidad;

  private BigDecimal precioUnitario;

  private BigDecimal descuentoAplicado;

  private BigDecimal subtotal;
}
