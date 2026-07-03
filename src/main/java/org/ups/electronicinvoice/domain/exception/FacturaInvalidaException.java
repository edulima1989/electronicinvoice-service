package org.ups.electronicinvoice.domain.exception;

public class FacturaInvalidaException extends RuntimeException {

  public FacturaInvalidaException(String mensaje) {
    super(mensaje);
  }
}
