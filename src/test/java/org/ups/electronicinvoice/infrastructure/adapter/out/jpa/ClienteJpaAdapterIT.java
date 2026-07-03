package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.ups.electronicinvoice.domain.model.Cliente;

import java.util.Optional;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
@Import(ClienteJpaAdapter.class)
@Sql({"/db/schema.sql", "/db/data.sql"})
class ClienteJpaAdapterIT {

  @Autowired
  private ClienteJpaAdapter adapter;

  @Test
  @DisplayName("Dado cliente id=1 en BD, cuando buscarPorId, entonces retorna Optional con sus datos")
  void encuentraClienteExistente() {
    Optional<Cliente> resultado = adapter.buscarPorId(1L);

    assertThat(resultado).isPresent();
    assertThat(resultado.get().getNombre()).isEqualTo("Empresa XYZ S.A.");
  }

  @Test
  @DisplayName("Dado id inexistente, cuando buscarPorId, entonces retorna Optional vacio")
  void retornaVacioSiNoExiste() {
    Optional<Cliente> resultado = adapter.buscarPorId(9999L);

    assertThat(resultado).isEmpty();
  }
}
