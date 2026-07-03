package org.ups.electronicinvoice.domain.exception;

public class ProductoNoEncontradoException extends RuntimeException {

  public ProductoNoEncontradoException(String mensaje) {
    super(mensaje);
  }
}
