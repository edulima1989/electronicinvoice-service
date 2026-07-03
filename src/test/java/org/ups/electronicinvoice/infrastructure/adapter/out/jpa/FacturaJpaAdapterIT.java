package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.LineaFactura;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
@Import(FacturaJpaAdapter.class)
@Sql({"/db/schema.sql", "/db/data.sql"})
class FacturaJpaAdapterIT {

  @Autowired
  private FacturaJpaAdapter adapter;

  @Test
  @DisplayName("Dado una Factura valida, cuando guardar, entonces retorna Factura con id asignado")
  void guardaFacturaValida() {
    Cliente cliente = new Cliente(1L, "Empresa XYZ S.A.", "1790012345001", "Av. Principal 123, Quito");
    LineaFactura linea = new LineaFactura(10L, "Laptop Dell XPS 15", 2,
        new BigDecimal("50.00"), new BigDecimal("8.00"), new BigDecimal("84.00"));
    Factura factura = new Factura(null, "F-2026-000001", LocalDateTime.now(), cliente, List.of(linea),
        new BigDecimal("84.00"), new BigDecimal("0.15"), new BigDecimal("12.60"), new BigDecimal("96.60"));

    Factura guardada = adapter.guardar(factura);

    assertThat(guardada.getId()).isNotNull();
  }

  @Test
  @DisplayName("Dado dos llamadas a generarNumeroFactura, cuando se comparan, entonces son distintas y siguen el formato")
  void generaNumerosUnicosYConFormato() {
    String primero = adapter.generarNumeroFactura();
    String segundo = adapter.generarNumeroFactura();

    assertThat(primero).isNotEqualTo(segundo);
    assertThat(primero).matches("F-\\d{4}-\\d{6}");
    assertThat(segundo).matches("F-\\d{4}-\\d{6}");
  }
}
