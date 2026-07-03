package org.ups.electronicinvoice.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.ups.electronicinvoice.domain.exception.FacturaInvalidaException;

class FacturaTest {

  private final Cliente cliente = new Cliente(1L, "Empresa XYZ S.A.", "1790012345001", "Av. Principal 123, Quito");

  @Nested
  @DisplayName("Factura.emitir")
  class Emitir {

    @Test
    @DisplayName("Dado cliente y lineas con y sin descuento, cuando emitir, entonces calcula base imponible, iva y total correctos")
    void calculaTotalesCorrectos() {
      LineaFactura linea1 = new LineaFactura(10L, "Laptop Dell XPS 15", 2,
          new BigDecimal("50.00"), new BigDecimal("8.00"), new BigDecimal("84.00"));
      LineaFactura linea2 = new LineaFactura(11L, "Mouse Logitech MX", 1,
          new BigDecimal("30.00"), BigDecimal.ZERO, new BigDecimal("30.00"));

      Factura factura = Factura.emitir("F-2026-000001", cliente, List.of(linea1, linea2), new BigDecimal("0.15"));

      assertThat(factura.getBaseImponible()).isEqualByComparingTo("114.00");
      assertThat(factura.getIva()).isEqualByComparingTo("17.10");
      assertThat(factura.getTotal()).isEqualByComparingTo("131.10");
    }

    @Test
    @DisplayName("Dado lista vacia de lineas, cuando emitir, entonces lanza FacturaInvalidaException")
    void rechazaListaVaciaDeLineas() {
      assertThatThrownBy(() -> Factura.emitir("F-2026-000002", cliente, List.of(), new BigDecimal("0.15")))
          .isInstanceOf(FacturaInvalidaException.class);
    }
  }

  @Nested
  @DisplayName("Descuento.calcularDescuentoAplicado")
  class CalcularDescuentoAplicado {

    @Test
    @DisplayName("Dado descuento PORCENTAJE 16%, cuando calcula sobre 50.00, entonces retorna 8.00")
    void calculaDescuentoPorcentaje() {
      Descuento descuento = new Descuento(1L, DescuentoTipo.PORCENTAJE, new BigDecimal("16"),
          LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

      BigDecimal resultado = descuento.calcularDescuentoAplicado(new BigDecimal("50.00"));

      assertThat(resultado).isEqualByComparingTo("8.00");
    }

    @Test
    @DisplayName("Dado descuento MONTO_FIJO 5.00, cuando calcula sobre 30.00, entonces retorna 5.00")
    void calculaDescuentoMontoFijo() {
      Descuento descuento = new Descuento(2L, DescuentoTipo.MONTO_FIJO, new BigDecimal("5.00"),
          LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

      BigDecimal resultado = descuento.calcularDescuentoAplicado(new BigDecimal("30.00"));

      assertThat(resultado).isEqualByComparingTo("5.00");
    }

    @Test
    @DisplayName("Dado descuento MONTO_FIJO mayor al precio, cuando calcula, entonces retorna el precio (capped)")
    void limitaDescuentoAlPrecio() {
      Descuento descuento = new Descuento(3L, DescuentoTipo.MONTO_FIJO, new BigDecimal("60.00"),
          LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

      BigDecimal resultado = descuento.calcularDescuentoAplicado(new BigDecimal("30.00"));

      assertThat(resultado).isEqualByComparingTo("30.00");
    }
  }

  @Nested
  @DisplayName("Descuento.estaActivo")
  class EstaActivo {

    @Test
    @DisplayName("Dado un descuento cuya vigencia incluye hoy, cuando estaActivo, entonces retorna true")
    void retornaTrueSiVigenciaIncluyeHoy() {
      Descuento descuento = new Descuento(4L, DescuentoTipo.PORCENTAJE, new BigDecimal("10"),
          LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));

      assertThat(descuento.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("Dado un descuento cuya vigencia ya expiro, cuando estaActivo, entonces retorna false")
    void retornaFalseSiVigenciaExpiro() {
      Descuento descuento = new Descuento(5L, DescuentoTipo.PORCENTAJE, new BigDecimal("10"),
          LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));

      assertThat(descuento.estaActivo()).isFalse();
    }

    @Test
    @DisplayName("Dado un descuento cuya vigencia aun no inicia, cuando estaActivo, entonces retorna false")
    void retornaFalseSiVigenciaNoIniciada() {
      Descuento descuento = new Descuento(6L, DescuentoTipo.PORCENTAJE, new BigDecimal("10"),
          LocalDate.now().plusDays(1), LocalDate.now().plusDays(10));

      assertThat(descuento.estaActivo()).isFalse();
    }
  }

  @Nested
  @DisplayName("Descuento getters")
  class Getters {

    @Test
    @DisplayName("Dado un descuento, cuando se consultan sus campos, entonces retornan los valores del constructor")
    void exponeSusCampos() {
      LocalDate desde = LocalDate.of(2026, 1, 1);
      LocalDate hasta = LocalDate.of(2026, 12, 31);
      Descuento descuento = new Descuento(7L, DescuentoTipo.MONTO_FIJO, new BigDecimal("5.00"), desde, hasta);

      assertThat(descuento.getId()).isEqualTo(7L);
      assertThat(descuento.getTipo()).isEqualTo(DescuentoTipo.MONTO_FIJO);
      assertThat(descuento.getValor()).isEqualByComparingTo("5.00");
      assertThat(descuento.getVigenciaDesde()).isEqualTo(desde);
      assertThat(descuento.getVigenciaHasta()).isEqualTo(hasta);
    }
  }

  @Nested
  @DisplayName("LineaFactura.crearDesde")
  class CrearDesde {

    @Test
    @DisplayName("Dado producto sin descuento activo, cuando crea la linea, entonces descuentoAplicado es 0 y subtotal es el precio completo")
    void productoSinDescuentoActivo() {
      Producto producto = new Producto(11L, "Mouse Logitech MX", new BigDecimal("30.00"), null);

      LineaFactura linea = LineaFactura.crearDesde(producto, 1);

      assertThat(linea.getDescuentoAplicado()).isEqualByComparingTo("0.00");
      assertThat(linea.getSubtotal()).isEqualByComparingTo("30.00");
    }
  }
}
