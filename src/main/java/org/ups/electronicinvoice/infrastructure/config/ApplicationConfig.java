package org.ups.electronicinvoice.infrastructure.config;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaUseCase;
import org.ups.electronicinvoice.application.port.out.BuscarClientePort;
import org.ups.electronicinvoice.application.port.out.BuscarProductoPort;
import org.ups.electronicinvoice.application.port.out.GuardarFacturaPort;
import org.ups.electronicinvoice.application.usecase.EmitirFacturaService;

@Configuration
public class ApplicationConfig {

  @Bean
  public EmitirFacturaUseCase emitirFacturaUseCase(
      BuscarClientePort buscarClientePort,
      BuscarProductoPort buscarProductoPort,
      GuardarFacturaPort guardarFacturaPort,
      @Value("${factura.tasa-iva}") BigDecimal tasaIva) {
    return new EmitirFacturaService(buscarClientePort, buscarProductoPort, guardarFacturaPort, tasaIva);
  }
}
