package org.ups.electronicinvoice.domain.exception;

public class ClienteNoEncontradoException extends RuntimeException {

  public ClienteNoEncontradoException(String mensaje) {
    super(mensaje);
  }
}
