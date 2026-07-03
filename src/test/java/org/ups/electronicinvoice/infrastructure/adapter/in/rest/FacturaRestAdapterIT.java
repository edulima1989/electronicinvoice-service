package org.ups.electronicinvoice.infrastructure.adapter.in.rest;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaUseCase;
import org.ups.electronicinvoice.domain.exception.ClienteNoEncontradoException;
import org.ups.electronicinvoice.domain.exception.FacturaInvalidaException;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.LineaFactura;
import org.ups.electronicinvoice.infrastructure.config.GlobalExceptionHandler;

@WebMvcTest(controllers = FacturaRestAdapter.class)
@Import(GlobalExceptionHandler.class)
class FacturaRestAdapterIT {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private EmitirFacturaUseCase emitirFacturaUseCase;

  @Test
  @DisplayName("Dado request valido, cuando POST /facturas, entonces HTTP 201 con el cuerpo de la factura")
  void emiteFacturaExitosamente() throws Exception {
    Cliente cliente = new Cliente(1L, "Empresa XYZ S.A.", "1790012345001", "Av. Principal 123, Quito");
    LineaFactura linea = new LineaFactura(10L, "Laptop Dell XPS 15", 2,
        new BigDecimal("50.00"), new BigDecimal("8.00"), new BigDecimal("84.00"));
    Factura factura = new Factura(1L, "F-2026-000001", LocalDateTime.now(), cliente, List.of(linea),
        new BigDecimal("84.00"), new BigDecimal("0.15"), new BigDecimal("12.60"), new BigDecimal("96.60"));

    when(emitirFacturaUseCase.emitir(any())).thenReturn(factura);

    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[{\"productoId\":10,\"cantidad\":2}]}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.numero", is("F-2026-000001")))
        .andExpect(jsonPath("$.fechaEmision", notNullValue()))
        .andExpect(jsonPath("$.cliente.nombre", is("Empresa XYZ S.A.")))
        .andExpect(jsonPath("$.cliente.identificacionFiscal", is("1790012345001")))
        .andExpect(jsonPath("$.total", is(96.60)))
        .andExpect(jsonPath("$.lineas[0].descuentoAplicado", is(8.00)));
  }

  @Test
  @DisplayName("Dado cliente no encontrado, cuando POST /facturas, entonces HTTP 404 con codigo CLIENTE_NO_ENCONTRADO")
  void rechazaClienteNoEncontrado() throws Exception {
    when(emitirFacturaUseCase.emitir(any())).thenThrow(new ClienteNoEncontradoException("No se encontró el cliente con id 9999"));

    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":9999,\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo", is("CLIENTE_NO_ENCONTRADO")));
  }

  @Test
  @DisplayName("Dado que el use case rechaza la factura como invalida, cuando POST /facturas, entonces HTTP 400 con codigo FACTURA_INVALIDA")
  void rechazaFacturaInvalida() throws Exception {
    when(emitirFacturaUseCase.emitir(any())).thenThrow(new FacturaInvalidaException("El descuento no puede exceder el precio unitario"));

    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo", is("FACTURA_INVALIDA")));
  }

  @Test
  @DisplayName("Dado producto no encontrado, cuando POST /facturas, entonces HTTP 404 con codigo PRODUCTO_NO_ENCONTRADO")
  void rechazaProductoNoEncontrado() throws Exception {
    when(emitirFacturaUseCase.emitir(any()))
        .thenThrow(new org.ups.electronicinvoice.domain.exception.ProductoNoEncontradoException("No se encontró el producto con id 99"));

    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[{\"productoId\":99,\"cantidad\":1}]}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo", is("PRODUCTO_NO_ENCONTRADO")));
  }

  @Test
  @DisplayName("Dado request sin lineas, cuando POST /facturas, entonces HTTP 400 con codigo FACTURA_INVALIDA por validacion de esquema")
  void rechazaRequestSinLineasPorValidacion() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[]}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo", is("FACTURA_INVALIDA")));
  }

  @Test
  @DisplayName("Dado request sin clienteId, cuando POST /facturas, entonces HTTP 400 por validacion de esquema")
  void rechazaRequestSinClienteIdPorValidacion() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Dado clienteId nulo, cuando POST /facturas, entonces HTTP 400 por validacion de esquema")
  void rechazaClienteIdNuloPorValidacion() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":null,\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isBadRequest());
  }
}
