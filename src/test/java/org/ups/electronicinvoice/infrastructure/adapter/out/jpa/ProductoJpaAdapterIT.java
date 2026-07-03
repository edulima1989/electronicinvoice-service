package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.ups.electronicinvoice.domain.model.DescuentoTipo;
import org.ups.electronicinvoice.domain.model.Producto;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
@Import(ProductoJpaAdapter.class)
@Sql({"/db/schema.sql", "/db/data.sql"})
class ProductoJpaAdapterIT {

  @Autowired
  private ProductoJpaAdapter adapter;

  @Test
  @DisplayName("Dado producto id=10 con descuento activo, cuando buscarPorId, entonces retorna descuento PORCENTAJE")
  void encuentraProductoConDescuento() {
    Optional<Producto> resultado = adapter.buscarPorId(10L);

    assertThat(resultado).isPresent();
    assertThat(resultado.get().getDescuentoActivo()).isNotNull();
    assertThat(resultado.get().getDescuentoActivo().getTipo()).isEqualTo(DescuentoTipo.PORCENTAJE);
  }

  @Test
  @DisplayName("Dado producto id=11 sin descuento, cuando buscarPorId, entonces descuentoActivo es null")
  void encuentraProductoSinDescuento() {
    Optional<Producto> resultado = adapter.buscarPorId(11L);

    assertThat(resultado).isPresent();
    assertThat(resultado.get().getDescuentoActivo()).isNull();
  }
}
