package org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Entity
@Table(name = "facturas")
@Data
public class FacturaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String numero;

  private LocalDateTime fechaEmision;

  private Long clienteId;

  private String clienteNombre;

  private String clienteIdentificacionFiscal;

  private String clienteDireccion;

  private BigDecimal baseImponible;

  private BigDecimal tasaIva;

  private BigDecimal iva;

  private BigDecimal total;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "factura")
  private List<LineaFacturaEntity> lineas = new ArrayList<>();
}
