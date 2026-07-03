package org.ups.electronicinvoice.domain.model;

public class Cliente {

  private final Long id;
  private final String nombre;
  private final String identificacionFiscal;
  private final String direccion;

  public Cliente(Long id, String nombre, String identificacionFiscal, String direccion) {
    this.id = id;
    this.nombre = nombre;
    this.identificacionFiscal = identificacionFiscal;
    this.direccion = direccion;
  }

  public Long getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public String getIdentificacionFiscal() {
    return identificacionFiscal;
  }

  public String getDireccion() {
    return direccion;
  }
}
