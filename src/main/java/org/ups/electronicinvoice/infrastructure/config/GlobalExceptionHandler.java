package org.ups.electronicinvoice.infrastructure.config;

import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.ups.electronicinvoice.domain.exception.ClienteNoEncontradoException;
import org.ups.electronicinvoice.domain.exception.FacturaInvalidaException;
import org.ups.electronicinvoice.domain.exception.ProductoNoEncontradoException;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ClienteNoEncontradoException.class)
  public ResponseEntity<ErrorResponse> handleClienteNoEncontrado(ClienteNoEncontradoException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse("CLIENTE_NO_ENCONTRADO", ex.getMessage()));
  }

  @ExceptionHandler(ProductoNoEncontradoException.class)
  public ResponseEntity<ErrorResponse> handleProductoNoEncontrado(ProductoNoEncontradoException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse("PRODUCTO_NO_ENCONTRADO", ex.getMessage()));
  }

  @ExceptionHandler(FacturaInvalidaException.class)
  public ResponseEntity<ErrorResponse> handleFacturaInvalida(FacturaInvalidaException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse("FACTURA_INVALIDA", ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse("FACTURA_INVALIDA", "Solicitud inválida"));
  }

  private ErrorResponse errorResponse(String codigo, String mensaje) {
    return new ErrorResponse()
        .codigo(codigo)
        .mensaje(mensaje)
        .timestamp(OffsetDateTime.now());
  }
}
