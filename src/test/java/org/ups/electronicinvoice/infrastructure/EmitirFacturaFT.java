package org.ups.electronicinvoice.infrastructure;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class EmitirFacturaFT {

  @Autowired
  private MockMvc mockMvc;

  @Test
  @DisplayName("AC1: Dado cliente y productos con y sin descuento, cuando POST /facturas, entonces HTTP 201 con totales correctos en menos de 2s")
  void emiteFacturaCompletaConDescuentoAutomatico() throws Exception {
    long inicio = System.currentTimeMillis();

    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[{\"productoId\":10,\"cantidad\":2},{\"productoId\":11,\"cantidad\":1}]}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.lineas[0].descuentoAplicado", is(8.00)))
        .andExpect(jsonPath("$.lineas[0].subtotal", is(84.00)))
        .andExpect(jsonPath("$.lineas[1].descuentoAplicado", is(0.00)))
        .andExpect(jsonPath("$.lineas[1].subtotal", is(30.00)))
        .andExpect(jsonPath("$.baseImponible", is(114.00)))
        .andExpect(jsonPath("$.iva", is(17.10)))
        .andExpect(jsonPath("$.total", is(131.10)))
        .andExpect(jsonPath("$.numero", matchesPattern("F-\\d{4}-\\d{6}")))
        .andExpect(jsonPath("$.fechaEmision", notNullValue()))
        .andExpect(jsonPath("$.cliente.nombre", is("Empresa XYZ S.A.")))
        .andExpect(jsonPath("$.cliente.identificacionFiscal", is("1790012345001")));

    long duracionMs = System.currentTimeMillis() - inicio;
    org.assertj.core.api.Assertions.assertThat(duracionMs).isLessThan(2000L);
  }

  @Test
  @DisplayName("AC2: Dado producto con descuento activo, cuando se agrega sin campo extra en el request, entonces el descuento se aplica automaticamente")
  void aplicaDescuentoAutomaticamenteSinEntradaManual() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.lineas[0].descuentoAplicado").value(org.hamcrest.Matchers.greaterThan(0.0)));
  }

  @Test
  @DisplayName("AC3: Dado clienteId inexistente, cuando POST /facturas, entonces HTTP 404")
  void rechazaClienteInexistente() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":9999,\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("AC4: Dado factura sin lineas, cuando POST /facturas, entonces HTTP 400")
  void rechazaFacturaSinLineas() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"clienteId\":1,\"lineas\":[]}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("AC5: Dado factura sin clienteId, cuando POST /facturas, entonces HTTP 400 por validacion de esquema")
  void rechazaFacturaSinClienteId() throws Exception {
    mockMvc.perform(post("/facturas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"lineas\":[{\"productoId\":10,\"cantidad\":1}]}"))
        .andExpect(status().isBadRequest());
  }
}
