package org.ups.electronicinvoice.infrastructure.adapter.out.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "clientes")
@Data
public class ClienteEntity {

  @Id
  private Long id;

  private String nombre;

  private String identificacionFiscal;

  private String direccion;
}
